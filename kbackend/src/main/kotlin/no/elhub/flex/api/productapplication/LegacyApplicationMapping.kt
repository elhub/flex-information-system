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
 * Keeps the deprecated fields of a product application and its `application_details` in sync, so that clients
 * can keep sending mFRR applications in the old format.
 *
 * TODO(phase 2): remove together with the deprecated fields.
 */
object LegacyApplicationMapping {
    private val legacyFields = listOf(MAX_UP, MAX_DOWN, RAMPING_CAPABILITY, RAMPING_DESCRIPTION, ADDITIONAL_INFORMATION)

    /** The fields that an mFRR section needs, which together make up the legacy mFRR fields. */
    private val sectionFields = listOf(MAX_UP, MAX_DOWN, RAMPING_CAPABILITY, RAMPING_DESCRIPTION)

    /**
     * Maps the [body] of a create or update request, given the [current] application (null when creating).
     * The sync only applies to applications with mFRR as only product type, and FCR applications must not
     * use the deprecated fields.
     */
    fun apply(body: JsonObject, current: JsonObject?, types: List<ProductTypeRef>): Either<Violation, JsonObject> =
        when {
            types.any { it.group == FCR_GROUP } -> forFcr(body, current)
            types.map { it.businessId } == listOf(MFRR) -> forMfrr(body, current)
            else -> body.right()
        }

    private fun forFcr(body: JsonObject, current: JsonObject?): Either<Violation, JsonObject> {
        val used = legacyFields.filter { body[it].isSet() }
        if (used.isNotEmpty()) {
            return Violation(VAL013, "${used.joinToString()} cannot be used for FCR, use application_details").left()
        }
        if (body[APPLICATION_DETAILS] !is JsonObject) return body.right()
        // the application moved to FCR: the old values no longer apply
        val cleared = legacyFields.filter { it !in body && current?.get(it).isSet() }
        return JsonObject(body + cleared.associateWith { JsonNull }).right()
    }

    private fun forMfrr(body: JsonObject, current: JsonObject?): Either<Violation, JsonObject> {
        val legacyChanged = legacyFields.any { it in body }
        val details = body[APPLICATION_DETAILS]
        if (!legacyChanged && details == null) return body.right()

        if (details !is JsonObject) {
            return if (details == null) fromLegacy(body, current) else body.right()
        }

        val fromDetails = legacyOf(details)
        val conflicting = legacyFields.filter { it in body && !same(body[it], fromDetails.getValue(it)) }
        if (conflicting.isNotEmpty()) {
            return Violation(
                VAL013,
                "${conflicting.joinToString()} differ from application_details, send only one of them",
            ).left()
        }
        return JsonObject(body + fromDetails).right()
    }

    /** The old format: the application details are built from the deprecated fields, with those of [current] as fallback. */
    private fun fromLegacy(body: JsonObject, current: JsonObject?): Either<Violation, JsonObject> {
        val merged = legacyFields.associateWith { body[it] ?: current?.get(it) ?: JsonNull }
        val built = detailsOf(merged)
        if (built != null) return JsonObject(body + (APPLICATION_DETAILS to built)).right()
        return if (current?.get(APPLICATION_DETAILS).isSet()) {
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

    private fun same(a: JsonElement?, b: JsonElement?): Boolean {
        if (!a.isSet() || !b.isSet()) return !a.isSet() && !b.isSet()
        val x = (a as? JsonPrimitive)?.contentOrNull
        val y = (b as? JsonPrimitive)?.contentOrNull
        val numberX = x?.toBigDecimalOrNull()
        val numberY = y?.toBigDecimalOrNull()
        return if (numberX != null && numberY != null) numberX.compareTo(numberY) == 0 else x == y
    }
}
