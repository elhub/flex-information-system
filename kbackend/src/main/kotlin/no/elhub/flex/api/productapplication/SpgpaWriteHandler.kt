package no.elhub.flex.api.productapplication

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import io.ktor.server.request.receiveText
import io.ktor.server.response.respondText
import io.ktor.server.routing.RoutingCall
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import no.elhub.flex.api.model.dto.generated.models.ErrorMessage
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationCreateRequest
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationUpdateRequest
import no.elhub.flex.api.postgrest.databaseErrorMessage
import no.elhub.flex.api.postgrest.databaseErrorStatus
import no.elhub.flex.api.postgrest.defaultRequiredScope
import no.elhub.flex.api.routes.data.DATA_API_MOUNT_PATH
import no.elhub.flex.api.util.respondError
import no.elhub.flex.api.validation.validateRequest
import no.elhub.flex.auth.plugin.accessToken
import no.elhub.flex.auth.plugin.requireCallerScope
import no.elhub.flex.auth.token.toFlexPrincipal
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import java.sql.Connection
import java.sql.SQLException

private val logger = KotlinLogging.logger {}

const val SPGPA_RESOURCE = "service_providing_group_product_application"
private const val PRODUCT_TYPE_IDS = "product_type_ids"
private const val APPLICATION_DETAILS = "application_details"
private const val ASSESSMENT_DETAILS = "assessment_details"
private const val STATUS = "status"
private const val PREQUALIFIED = "prequalified"

/** An answer to the caller: the status and the JSON body. */
private data class Answer(val status: HttpStatusCode, val body: String)

private fun error(status: HttpStatusCode, error: ErrorMessage) =
    Answer(status, Json.encodeToString(ErrorMessage.serializer(), error))

private fun badRequest(messages: List<String>) =
    error(HttpStatusCode.BadRequest, ErrorMessage(code = "HTTP400", message = messages.joinToString("; ")))

/** PostgREST's answer when a single object is updated and no row matches, e.g. because of row level security. */
private val notUpdatable = error(
    HttpStatusCode.NotAcceptable,
    ErrorMessage(code = "PGRST116", message = "User cannot update this resource", details = "The result contains 0 rows"),
)

/**
 * Creates and updates service providing group product applications. The request is checked against the generated
 * request model and its validation annotations, then the product types and the details are validated (SPGPA-VAL012, SPGPA-VAL013 and SPGPA-VAL014) and the deprecated
 * fields are mapped, and the application is written, in one transaction with the rights of the caller.
 */
class SpgpaWriteHandler {
    suspend fun create(call: RoutingCall) = handle(call, id = null)

    suspend fun update(call: RoutingCall) {
        val id = call.pathParameters["id"]?.toLongOrNull()
            ?: return call.respondError(HttpStatusCode.BadRequest, ErrorMessage(code = "HTTP400", message = "id must be an integer"))
        handle(call, id)
    }

    private suspend fun handle(call: RoutingCall, id: Long?) {
        val method = call.request.httpMethod
        if (!call.requireCallerScope(defaultRequiredScope(method, call.request.path().removePrefix(DATA_API_MOUNT_PATH)))) return

        val answer = parse(call.receiveText()).fold(
            ifLeft = { it },
            ifRight = { body -> write(call, method, id, body) },
        )
        call.respondText(answer.body, ContentType.Application.Json, answer.status)
    }

    private fun parse(text: String): Either<Answer, JsonObject> =
        runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull()?.right()
            ?: badRequest(listOf("The request body must be a JSON object")).left()

    private suspend fun write(call: RoutingCall, method: HttpMethod, id: Long?, body: JsonObject): Answer {
        val invalid = if (id == null) {
            validateRequest(ServiceProvidingGroupProductApplicationCreateRequest.serializer(), body)
        } else {
            validateRequest(ServiceProvidingGroupProductApplicationUpdateRequest.serializer(), body)
        }
        if (invalid.isNotEmpty()) return badRequest(invalid)

        return try {
            with(call.accessToken.toFlexPrincipal()) {
                flexTransaction { conn -> writeInTransaction(conn, id, body) }
            }.fold({ it }, { it })
        } catch (e: SQLException) {
            databaseError(method, e)
        } catch (e: IllegalStateException) {
            // the exceptions of the database are wrapped by the transaction
            generateSequence<Throwable>(e) { it.cause }.filterIsInstance<SQLException>().firstOrNull()
                ?.let { databaseError(method, it) }
                ?: throw e
        }
    }

    private fun databaseError(method: HttpMethod, e: SQLException): Answer {
        val status = databaseErrorStatus(e.sqlState.orEmpty())
        if (status.value >= HttpStatusCode.InternalServerError.value) logger.error(e) { "Could not write a product application" }
        return error(status, databaseErrorMessage(method, e))
    }

    /** Validates and writes the application. A [Either.Left] rolls the transaction back. */
    private fun writeInTransaction(conn: Connection, id: Long?, body: JsonObject): Either<Answer, Answer> {
        // like PostgREST: the triggers of the tables refer to other tables without their schema
        conn.createStatement().use { it.execute("SET LOCAL search_path TO api, flex, public") }

        val current = id?.let { SpgpaWriteRepository.currentApplication(conn, it) ?: return notUpdatable.left() }

        val currentIds = idsOf(current?.get(PRODUCT_TYPE_IDS))
        val ids = if (PRODUCT_TYPE_IDS in body) idsOf(body[PRODUCT_TYPE_IDS]) else currentIds
        val types = ids?.let { SpgpaWriteRepository.productTypes(conn, it) }.orEmpty()

        // without product types, or with unknown ones, the rules of the database apply
        val mapped = if (ids.isNullOrEmpty() || types.size != ids.toSet().size) {
            body
        } else {
            validated(body, current, currentIds, ids, types).getOrElse { return it.left() }
        }

        val written = if (id == null) SpgpaWriteRepository.insert(conn, mapped) else SpgpaWriteRepository.update(conn, id, mapped) ?: return notUpdatable.left()
        val status = if (id == null) HttpStatusCode.Created else HttpStatusCode.OK
        return Answer(status, SpgpaWriteRepository.application(conn, written)!!).right()
    }

    private fun validated(
        body: JsonObject,
        current: JsonObject?,
        currentIds: List<Long>?,
        ids: List<Long>,
        types: List<ProductTypeRef>,
    ): Either<Answer, JsonObject> {
        val productTypesChanged = currentIds?.toSet() != ids.toSet()
        val violations = mutableListOf<Violation>()
        if (productTypesChanged) violations += ProductApplicationValidator.validateCombination(types)

        val mapped = LegacyApplicationMapping.apply(body, current, types).fold(
            ifLeft = {
                violations += it
                body
            },
            ifRight = { it },
        )

        if (productTypesChanged || APPLICATION_DETAILS in mapped) {
            violations += ProductApplicationValidator.validateApplicationDetails(types, effective(mapped, current, APPLICATION_DETAILS))
        }
        if (productTypesChanged || ASSESSMENT_DETAILS in mapped) {
            violations += ProductApplicationValidator.validateAssessmentDetails(types, effective(mapped, current, ASSESSMENT_DETAILS))
        }
        // the assessment is required when the request sets the status to prequalified
        if ((mapped[STATUS] as? JsonPrimitive)?.contentOrNull == PREQUALIFIED) {
            violations += ProductApplicationValidator.validateAssessmentRequired(types, effective(mapped, current, ASSESSMENT_DETAILS))
        }

        return if (violations.isEmpty()) mapped.right() else badRequest(violations.map { "${it.rule}: ${it.message}" }).left()
    }

    private fun effective(request: JsonObject, current: JsonObject?, field: String) =
        if (field in request) request[field] else current?.get(field)

    private fun idsOf(element: JsonElement?): List<Long>? =
        (element as? JsonArray)?.map { (it as? JsonPrimitive)?.longOrNull ?: return null }
}

private inline fun <A, B> Either<A, B>.getOrElse(default: (A) -> B): B = fold(default) { it }
