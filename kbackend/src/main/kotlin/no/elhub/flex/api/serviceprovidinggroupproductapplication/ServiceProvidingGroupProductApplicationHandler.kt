package no.elhub.flex.api.serviceprovidinggroupproductapplication

import arrow.core.Either
import arrow.core.flatMap
import arrow.core.left
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.right
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receiveText
import io.ktor.server.response.respondText
import io.ktor.server.routing.RoutingCall
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationCreateRequest
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationUpdateRequest
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetails
import no.elhub.flex.api.util.respondError
import no.elhub.flex.auth.plugin.accessToken
import no.elhub.flex.auth.token.toFlexPrincipal
import no.elhub.flex.config.flexSerializersModule
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import java.sql.Connection
import java.sql.SQLException

private const val APPLICATION_DETAILS = "application_details"
private const val ASSESSMENT_DETAILS = "assessment_details"

/** The columns that are written as they are in the request, with the type of their SQL value. */
private val PLAIN_COLUMNS = mapOf(
    "service_providing_group_id" to "bigint",
    "procuring_system_operator_id" to "bigint",
    "status" to "text",
    "prequalified_at" to "timestamptz",
    "verified_at" to "timestamptz",
    "complete_at" to "timestamptz",
    "requested_at" to "timestamptz",
)

/** The parts of a create or update request that decide what to write, besides the columns that are written as they are. */
private data class ParsedRequest(
    val body: JsonObject,
    val productTypeIds: List<Long>?,
    val legacy: LegacyRequest,
    val application: Field<SpgpaApplicationDetails?>,
    val assessment: Field<SpgpaAssessmentDetails?>,
)

/**
 * Create and update of applications.
 *
 * The product-specific details are validated here with the typed models: which details an application has depends
 * on its product types (SPGPA-VAL012 and SPGPA-VAL013), and the deprecated flat fields are kept in sync with the
 * details. The rows are written through the `api` view with the role of the caller, so the triggers, row level
 * security and field-level grants of the database still apply, and their errors are reported like PostgREST did.
 */
class ServiceProvidingGroupProductApplicationHandler {
    private val json = Json {
        serializersModule = flexSerializersModule
        explicitNulls = false
    }
    private val repo = ServiceProvidingGroupProductApplicationRepository(json)

    suspend fun create(call: RoutingCall) =
        handle(call, id = null, HttpStatusCode.Created) { body ->
            decode(ServiceProvidingGroupProductApplicationCreateRequest.serializer(), body).map { request ->
                ParsedRequest(
                    body = body,
                    productTypeIds = request.productTypeIds,
                    legacy = LegacyRequest.of(
                        body,
                        LegacyFields(
                            request.maximumActivePowerUp,
                            request.maximumActivePowerDown,
                            request.rampingCapability?.value,
                            request.rampingDescription,
                            request.additionalInformation,
                        ),
                    ),
                    application = body.field(APPLICATION_DETAILS, request.applicationDetails),
                    assessment = body.field(ASSESSMENT_DETAILS, request.assessmentDetails),
                )
            }
        }

    suspend fun update(call: RoutingCall) {
        val id = call.pathParameters["id"]?.toLongOrNull()
        if (id == null) {
            Either.Left(SpgpaFailure.badRequest("id should be an integer")).respond(call, HttpStatusCode.OK)
            return
        }
        handle(call, id, HttpStatusCode.OK) { body ->
            decode(ServiceProvidingGroupProductApplicationUpdateRequest.serializer(), body).map { request ->
                ParsedRequest(
                    body = body,
                    productTypeIds = request.productTypeIds.takeIf { "product_type_ids" in body },
                    legacy = LegacyRequest.of(
                        body,
                        LegacyFields(
                            request.maximumActivePowerUp,
                            request.maximumActivePowerDown,
                            request.rampingCapability?.value,
                            request.rampingDescription,
                            request.additionalInformation,
                        ),
                    ),
                    application = body.field(APPLICATION_DETAILS, request.applicationDetails),
                    assessment = body.field(ASSESSMENT_DETAILS, request.assessmentDetails),
                )
            }
        }
    }

    /** Reads the body, and writes the application: a new one if [id] is null. */
    private suspend fun handle(
        call: RoutingCall,
        id: Long?,
        status: HttpStatusCode,
        parse: (JsonObject) -> Either<SpgpaFailure, ParsedRequest>,
    ) {
        val principal = call.accessToken.toFlexPrincipal()
        either {
            val request = call.jsonObjectBody().flatMap(parse).bind()
            with(principal) { flexTransaction { conn -> write(conn, id, request) } }.bind()
        }.respond(call, status)
    }

    /** Writes the application, a new one if [id] is null, and gives its representation. */
    private fun write(conn: Connection, id: Long?, request: ParsedRequest): Either<SpgpaFailure, String> = either {
        db { repo.useSearchPathOfPostgrest(conn) }.bind()
        val current = id?.let { db { repo.lockForUpdate(conn, it) }.bind() ?: raise(SpgpaFailure.cannotUpdate()) }
        val currentTypeIds = current?.productTypeIds.orEmpty()
        val productTypeIds = request.productTypeIds ?: currentTypeIds

        val businessIds = db { repo.businessIds(conn, (productTypeIds + currentTypeIds).distinct()) }.bind()
        request.productTypeIds?.let { checkRequestedProductTypes(it, businessIds).bind() }
        val productTypes = productTypeIds.mapNotNull { businessIds[it] }.toSet()
        val variant = ProductVariant.of(productTypes)

        val currentDetails = current?.let {
            CurrentDetails(it.application, it.assessment, ProductVariant.of(currentTypeIds.mapNotNull { typeId -> businessIds[typeId] }.toSet()))
        } ?: CurrentDetails()
        val application = applicationWithLegacy(variant, currentDetails, current?.legacy ?: LegacyFields.EMPTY, request.legacy, request.application)
            .mapLeft { SpgpaFailure.badRequest(it) }.bind()
        val productTypesChanged = request.productTypeIds != null && request.productTypeIds.toSet() != currentTypeIds.toSet()
        val details = resolveDetails(currentDetails, productTypes, productTypesChanged, application, request.assessment)
            .mapLeft { SpgpaFailure.badRequest(it) }.bind()
        val legacy = legacyColumns(variant, current?.legacy ?: LegacyFields.EMPTY, request.legacy, details.application)

        val columns = columns(request, details, legacy)
        val applicationId = if (id == null) {
            db { repo.insert(conn, columns) }.bind()
        } else {
            ensure(columns.isEmpty() || db { repo.update(conn, id, columns) }.bind()) { SpgpaFailure.cannotUpdate() }
            id
        }
        db { repo.representation(conn, applicationId) }.bind() ?: raise(SpgpaFailure.cannotUpdate())
    }

    private fun columns(request: ParsedRequest, details: DetailsWrite, legacy: Map<LegacyField, Any?>): List<SpgpaColumn> = buildList {
        PLAIN_COLUMNS.forEach { (name, cast) ->
            request.body[name]?.let { add(SpgpaColumn(name, (it as? JsonPrimitive)?.takeUnless { value -> value is JsonNull }?.content, cast)) }
        }
        request.productTypeIds?.let { ids -> add(SpgpaColumn("product_type_ids", ids, "bigint[]")) }
        (details.application as? Field.Value)?.let { field ->
            add(SpgpaColumn(APPLICATION_DETAILS, field.value?.let { json.encodeToString(SpgpaApplicationDetails.serializer(), it) }, "jsonb"))
        }
        (details.assessment as? Field.Value)?.let { field ->
            add(SpgpaColumn(ASSESSMENT_DETAILS, field.value?.let { json.encodeToString(SpgpaAssessmentDetails.serializer(), it) }, "jsonb"))
        }
        legacy.forEach { (field, value) -> add(SpgpaColumn(field.json, value, field.cast)) }
    }

    private suspend fun RoutingCall.jsonObjectBody(): Either<SpgpaFailure, JsonObject> =
        Either.catch { json.parseToJsonElement(receiveText()) }
            .mapLeft { SpgpaFailure.badRequest("Request body must be valid JSON") }
            .flatMap { element ->
                (element as? JsonObject)?.right() ?: SpgpaFailure.badRequest("Request body must be a JSON object").left()
            }

    private fun <T> decode(serializer: KSerializer<T>, body: JsonObject): Either<SpgpaFailure, T> =
        Either.catch { json.decodeFromJsonElement(serializer, body) }
            .mapLeft { SpgpaFailure.badRequest("Invalid request body: ${it.message.orEmpty().lineSequence().first()}") }

    private suspend fun Either<SpgpaFailure, String>.respond(call: RoutingCall, status: HttpStatusCode) {
        fold(
            ifLeft = { failure -> call.respondError(failure.status, failure.error) },
            ifRight = { body -> call.respondText(body, ContentType.Application.Json, status) },
        )
    }
}

private fun <T> JsonObject.field(name: String, value: T?): Field<T?> = if (name in this) Field.Value(value) else Field.Absent

private inline fun <T> db(block: () -> T): Either<SpgpaFailure, T> =
    Either.catch(block).mapLeft { e ->
        ((e as? SQLException) ?: (e.cause as? SQLException))?.toFailure() ?: throw e
    }

/** SPGPA-VAL012: the product types exist, and are an allowed combination. */
private fun checkRequestedProductTypes(ids: List<Long>, businessIds: Map<Long, String>): Either<SpgpaFailure, Unit> = either {
    val unknown = ids.filter { it !in businessIds }
    ensure(unknown.isEmpty()) { SpgpaFailure.badRequest("product_type_ids contains unknown product types: ${unknown.joinToString(", ")}") }
    val problems = checkProductTypeCombination(ids, ids.map { businessIds.getValue(it) })
    ensure(problems.isEmpty()) { SpgpaFailure.badRequest(problems) }
}
