package no.elhub.flex.api.productapplication

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.longOrNull
import no.elhub.flex.api.postgrest.PostgrestRouteVariant
import no.elhub.flex.api.postgrest.RequestRejection
import no.elhub.flex.auth.plugin.accessToken
import no.elhub.flex.auth.token.toFlexPrincipal
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.NotFoundError

private val logger = KotlinLogging.logger {}

private const val PRODUCT_TYPE_IDS = "product_type_ids"
private const val APPLICATION_DETAILS = "application_details"
private const val ASSESSMENT_DETAILS = "assessment_details"

private val applicationIdPath = Regex("^/service_providing_group_product_application/([0-9]+)$")

/**
 * Create and update of service providing group product applications: validates the product types and the details
 * (SPGPA-VAL012 and SPGPA-VAL013), and keeps the deprecated fields in sync, before the request goes to PostgREST.
 */
class SpgpaWriteVariant(
    private val repository: ProductApplicationRepository = ProductApplicationRepository(),
) : PostgrestRouteVariant {
    override suspend fun transformBody(
        call: ApplicationCall,
        method: HttpMethod,
        path: String,
        body: ByteArray,
    ): Either<RequestRejection, ByteArray> =
        with(call.accessToken.toFlexPrincipal()) { transform(method, path, body) }

    context(principal: FlexPrincipal)
    private suspend fun transform(method: HttpMethod, path: String, body: ByteArray): Either<RequestRejection, ByteArray> {
        // anything that is not a JSON object is left for PostgREST to reject
        val request = runCatching { Json.parseToJsonElement(body.decodeToString()) as? JsonObject }.getOrNull()
            ?: return body.right()

        val current = if (method == HttpMethod.Patch) {
            val id = applicationIdPath.matchEntire(path)?.groupValues?.get(1)?.toLong() ?: return body.right()
            when (val read = repository.application(id)) {
                is Either.Right -> read.value

                // not visible to the caller: PostgREST responds as it always did
                is Either.Left -> return if (read.value is NotFoundError) body.right() else failed(read.value.message)
            }
        } else {
            null
        }

        val currentIds = idsOf(current?.get(PRODUCT_TYPE_IDS))
        val ids = if (PRODUCT_TYPE_IDS in request) idsOf(request[PRODUCT_TYPE_IDS]) else currentIds
        if (ids.isNullOrEmpty()) return body.right()

        val types = when (val read = repository.productTypes(ids)) {
            is Either.Right -> read.value
            is Either.Left -> return failed(read.value.message)
        }
        // unknown product types are rejected by the database
        if (types.size != ids.toSet().size) return body.right()

        val productTypesChanged = currentIds?.toSet() != ids.toSet()
        val violations = mutableListOf<Violation>()
        if (productTypesChanged) violations += ProductApplicationValidator.validateCombination(types)

        val mapped = LegacyApplicationMapping.apply(request, current, types).fold(
            ifLeft = {
                violations += it
                request
            },
            ifRight = { it },
        )

        if (productTypesChanged || APPLICATION_DETAILS in mapped) {
            violations += ProductApplicationValidator.validateApplicationDetails(types, effective(mapped, current, APPLICATION_DETAILS))
        }
        if (productTypesChanged || ASSESSMENT_DETAILS in mapped) {
            violations += ProductApplicationValidator.validateAssessmentDetails(types, effective(mapped, current, ASSESSMENT_DETAILS))
        }

        if (violations.isNotEmpty()) {
            return RequestRejection(HttpStatusCode.BadRequest, violations.joinToString("; ") { "${it.rule}: ${it.message}" }).left()
        }
        return Json.encodeToString(JsonObject.serializer(), mapped).encodeToByteArray().right()
    }

    private fun effective(request: JsonObject, current: JsonObject?, field: String) =
        if (field in request) request[field] else current?.get(field)

    private fun idsOf(element: JsonElement?): List<Long>? =
        (element as? JsonArray)?.map { (it as? JsonPrimitive)?.longOrNull ?: return null }

    private fun failed(reason: String): Either<RequestRejection, ByteArray> {
        logger.error { "Could not validate a product application: $reason" }
        return RequestRejection(HttpStatusCode.InternalServerError, "Internal Server Error").left()
    }
}
