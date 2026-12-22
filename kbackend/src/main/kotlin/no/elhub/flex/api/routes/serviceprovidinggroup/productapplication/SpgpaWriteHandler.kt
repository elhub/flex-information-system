package no.elhub.flex.api.routes.serviceprovidinggroup.productapplication

import arrow.core.Either
import arrow.core.left
import arrow.core.raise.either
import arrow.core.right
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.routing.RoutingCall
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationCreateRequest
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationUpdateRequest
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetails
import no.elhub.flex.api.serviceprovidinggroup.productapplication.LegacyApplicationMapping
import no.elhub.flex.api.serviceprovidinggroup.productapplication.ProductApplicationValidator
import no.elhub.flex.api.serviceprovidinggroup.productapplication.ProductTypeRef
import no.elhub.flex.api.serviceprovidinggroup.productapplication.VAL013
import no.elhub.flex.api.serviceprovidinggroup.productapplication.Violation
import no.elhub.flex.api.serviceprovidinggroup.productapplication.db.SpgpaWriteRepository
import no.elhub.flex.api.util.pathParameter
import no.elhub.flex.api.validation.decodeStrict
import no.elhub.flex.api.validation.validateRequest
import no.elhub.flex.auth.plugin.accessToken
import no.elhub.flex.auth.token.toFlexPrincipal
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.NotFoundError
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.ValidationError
import no.elhub.flex.shared.http.AppError
import no.elhub.flex.shared.http.InternalServerError
import no.elhub.flex.shared.http.ParsingError
import no.elhub.flex.shared.http.ResourceNotFoundError
import no.elhub.flex.shared.http.respondJson
import no.elhub.flex.shared.tracing.TraceIdUtil.Companion.traceIdOrUnknown
import org.koin.core.annotation.Single

private val logger = KotlinLogging.logger {}

private const val PRODUCT_TYPE_IDS = "product_type_ids"
private const val APPLICATION_DETAILS = "application_details"
private const val ASSESSMENT_DETAILS = "assessment_details"
private const val STATUS = "status"
private const val PREQUALIFIED = "prequalified"

/**
 * Creates and updates service providing group product applications. The request is checked against the generated
 * request model and its validation annotations, then, in one transaction with the rights of the caller, the
 * application is read, the request is validated against it and its product types, and
 * the application is written.
 */
@Single(createdAtStart = true)
class SpgpaWriteHandler(private val repo: SpgpaWriteRepository) {
    suspend fun create(call: RoutingCall) {
        either {
            val body = call.jsonBody().bind()
            validRequest(ServiceProvidingGroupProductApplicationCreateRequest.serializer(), body).bind()
            write(call.accessToken.toFlexPrincipal(), id = null, body).bind()
        }.respondJson(call, HttpStatusCode.Created)
    }

    suspend fun update(call: RoutingCall) {
        either {
            val id = call.pathParameter("id").bind().toLongOrNull() ?: raise(ParsingError("id must be an integer"))
            val body = call.jsonBody().bind()
            validRequest(ServiceProvidingGroupProductApplicationUpdateRequest.serializer(), body).bind()
            write(call.accessToken.toFlexPrincipal(), id, body).bind()
        }.respondJson(call)
    }

    private suspend fun RoutingCall.jsonBody(): Either<AppError, JsonObject> =
        Either.catch { receive<JsonObject>() }.mapLeft { ParsingError("The request body must be a JSON object") }

    private fun <T : Any> validRequest(serializer: KSerializer<T>, body: JsonObject): Either<AppError, Unit> =
        validateRequest(serializer, body).let { problems ->
            if (problems.isEmpty()) Unit.right() else ParsingError(problems.joinToString("; ")).left()
        }

    private suspend fun write(principal: FlexPrincipal, id: Long?, body: JsonObject): Either<AppError, JsonObject> =
        with(principal) {
            flexTransaction {
                either {
                    val current = id?.let { repo.getForUpdate(it).mapLeft { e -> e.toAppError() }.bind() }
                    val types = productTypeIds(body, current)
                        ?.let { repo.getProductTypes(it).mapLeft { e -> e.toAppError() }.bind() }
                        .orEmpty()

                    val mapped = validateWrite(body, current, types).bind()

                    val written = if (id == null) repo.insert(mapped) else repo.update(id, mapped)
                    written.mapLeft { it.toAppError() }.bind()
                }
            }
        }

    private fun RepositoryError.toAppError(): AppError =
        when (this) {
            is NotFoundError -> ResourceNotFoundError("Application not found")

            is ValidationError -> ParsingError(message)

            else -> {
                logger.error { "Could not write a product application: $message" }
                InternalServerError(traceIdOrUnknown())
            }
        }
}

/** The ids of the product types that the application has after the request: those of the [body], or else those of the [current] application. */
private fun productTypeIds(body: JsonObject, current: JsonObject?): List<Long>? =
    idsOf(if (PRODUCT_TYPE_IDS in body) body[PRODUCT_TYPE_IDS] else current?.get(PRODUCT_TYPE_IDS))

/**
 * Validates the [body] and returns the fields to write, given the [current] application (null when creating)
 * and the [types] with the ids of [productTypeIds].
 */
private fun validateWrite(body: JsonObject, current: JsonObject?, types: List<ProductTypeRef>): Either<ParsingError, JsonObject> {
    val currentIds = idsOf(current?.get(PRODUCT_TYPE_IDS))
    val ids = productTypeIds(body, current)

    // without product types, or with unknown ones, the rules of the database apply
    if (ids.isNullOrEmpty() || types.size != ids.toSet().size) return body.right()

    val productTypesChanged = currentIds?.toSet() != ids.toSet()
    val violations = mutableListOf<Violation>()
    if (productTypesChanged) {
        // the details cannot be checked against product types that are not valid
        val combination = ProductApplicationValidator.validateCombination(types)
        if (combination.isNotEmpty()) {
            return ParsingError(combination.joinToString("; ") { "${it.rule}: ${it.message}" }).left()
        }
    }

    val mapped = LegacyApplicationMapping.apply(body, current, types).fold(
        ifLeft = { return ParsingError("${it.rule}: ${it.message}").left() },
        ifRight = { it },
    )

    val application = details(SpgpaApplicationDetails.serializer(), APPLICATION_DETAILS, effective(mapped, current, APPLICATION_DETAILS))
    val assessment = details(SpgpaAssessmentDetails.serializer(), ASSESSMENT_DETAILS, effective(mapped, current, ASSESSMENT_DETAILS))

    if (productTypesChanged || APPLICATION_DETAILS in mapped) {
        violations += application.fold({ listOf(it) }, { ProductApplicationValidator.validateApplicationDetails(types, it) })
    }
    if (productTypesChanged || ASSESSMENT_DETAILS in mapped) {
        violations += assessment.fold({ listOf(it) }, { ProductApplicationValidator.validateAssessmentDetails(types, it) })
    }
    // the assessment is required when the request sets the status to prequalified
    if ((mapped[STATUS] as? JsonPrimitive)?.contentOrNull == PREQUALIFIED) {
        assessment.onRight { violations += ProductApplicationValidator.validateAssessmentRequired(types, it) }
    }

    return if (violations.isEmpty()) {
        mapped.right()
    } else {
        ParsingError(violations.joinToString("; ") { "${it.rule}: ${it.message}" }).left()
    }
}

private fun effective(request: JsonObject, current: JsonObject?, field: String) =
    if (field in request) request[field] else current?.get(field)

private fun <T : Any> details(serializer: KSerializer<T>, field: String, element: JsonElement?): Either<Violation, T?> =
    if (element == null || element is JsonNull) {
        null.right()
    } else {
        decodeStrict(serializer, element).mapLeft { Violation(VAL013, "$field is not valid: $it") }
    }

private fun idsOf(element: JsonElement?): List<Long>? =
    (element as? JsonArray)?.map { (it as? JsonPrimitive)?.longOrNull ?: return null }
