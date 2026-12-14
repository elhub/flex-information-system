package no.elhub.flex.api.productapplication

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.FCR_GROUP
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.MFRR
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.MFRR_GROUP

private const val APPLICATION_DETAILS = "application_details"
private const val ADDITIONAL_INFORMATION = "additional_information"
private const val MAX_UP = "maximum_active_power_up"
private const val MAX_DOWN = "maximum_active_power_down"
private const val RAMPING_CAPABILITY = "ramping_capability"
private const val RAMPING_DESCRIPTION = "ramping_description"

/**
 * Accepts mFRR applications in the old format, with the deprecated fields instead of `application_details`.
 *
 * - The old format is stored as before, and `application_details` is built from it.
 * - The new format is stored in `application_details` only, and clears the deprecated fields.
 * - A request cannot use both formats.
 *
 * TODO(phase 2): remove together with the deprecated fields.
 */
object LegacyApplicationMapping {
    private val legacyFields = listOf(MAX_UP, MAX_DOWN, RAMPING_CAPABILITY, RAMPING_DESCRIPTION, ADDITIONAL_INFORMATION)

    /** The fields of the mFRR section, which are deprecated fields of the application. */
    private val sectionFields = listOf(MAX_UP, MAX_DOWN, RAMPING_CAPABILITY, RAMPING_DESCRIPTION)

    /**
     * Maps the [body] of a create or update request, given the [current] application (null when creating).
     * Only FCR applications and applications with mFRR as only product type have application details.
     */
    fun apply(body: JsonObject, current: JsonObject?, types: List<ProductTypeRef>): Either<Violation, JsonObject> {
        val isFcr = types.any { it.group == FCR_GROUP }
        val isMfrr = types.map { it.businessId } == listOf(MFRR)
        if (!isFcr && !isMfrr) return body.right()

        val used = legacyFields.filter { body[it].isSet() }
        return when {
            body[APPLICATION_DETAILS] is JsonObject && used.isNotEmpty() ->
                Violation(VAL013, "${used.joinToString()} cannot be used together with application_details").left()

            body[APPLICATION_DETAILS] is JsonObject -> clearLegacy(body, current).right()

            isFcr && used.isNotEmpty() ->
                Violation(VAL013, "${used.joinToString()} cannot be used for FCR, use application_details").left()

            isMfrr && legacyFields.any { it in body } -> fromLegacy(body, current)

            else -> body.right()
        }
    }

    /** The new format: the deprecated fields of the application no longer apply. */
    private fun clearLegacy(body: JsonObject, current: JsonObject?): JsonObject {
        val cleared = legacyFields.filter { it !in body && current?.get(it).isSet() }
        return JsonObject(body + cleared.associateWith { JsonNull })
    }

    /**
     * The old format: the deprecated fields are completed with the values of [current], and the application
     * details are built from them.
     */
    private fun fromLegacy(body: JsonObject, current: JsonObject?): Either<Violation, JsonObject> {
        val currentDetails = current?.get(APPLICATION_DETAILS) as? JsonObject
        val fromCurrentDetails = currentDetails?.let(::legacyOf).orEmpty()
        val merged = legacyFields.associateWith { field ->
            body[field] ?: current?.get(field)?.takeIf { it.isSet() } ?: fromCurrentDetails[field] ?: JsonNull
        }
        val built = detailsOf(merged)
        if (built != null) return JsonObject(body + merged + (APPLICATION_DETAILS to built)).right()
        return if (currentDetails != null) {
            Violation(VAL013, "${sectionFields.joinToString()} are required for manual frequency restoration").left()
        } else {
            // not an application with details: the rules of the database apply
            body.right()
        }
    }

    private fun detailsOf(legacy: Map<String, JsonElement>): JsonObject? {
        if (sectionFields.any { !legacy.getValue(it).isSet() }) return null
        val description = legacy.getValue(RAMPING_DESCRIPTION)
        if ((description as? JsonPrimitive)?.contentOrNull.isNullOrEmpty()) return null
        val section = JsonObject(sectionFields.associateWith { legacy.getValue(it) })
        val additionalInformation = legacy.getValue(ADDITIONAL_INFORMATION)
        return JsonObject(
            buildMap {
                if (additionalInformation.isSet()) put(ADDITIONAL_INFORMATION, additionalInformation)
                put(MFRR_GROUP, JsonObject(mapOf(MFRR to section)))
            },
        )
    }

    private fun legacyOf(details: JsonObject): Map<String, JsonElement> {
        val section = ((details[MFRR_GROUP] as? JsonObject)?.get(MFRR)) as? JsonObject
        return sectionFields.associateWith { section?.get(it) ?: JsonNull } +
            (ADDITIONAL_INFORMATION to (details[ADDITIONAL_INFORMATION] ?: JsonNull))
    }

    private fun JsonElement?.isSet() = this != null && this !is JsonNull
}
