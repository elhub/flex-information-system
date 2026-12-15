package no.elhub.flex.api.productapplication

import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.left
import arrow.core.right
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.decodeFromJsonElement
import no.elhub.flex.api.model.dto.generated.models.SpgpaActivePower
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetails
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.FCR_DISTURBANCE
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.FCR_GROUP
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.FCR_NORMAL
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.MFRR
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.MFRR_GROUP
import no.elhub.flex.config.flexSerializersModule

/** A broken validation rule, with the id of the rule as in the documentation of the resource. */
data class Violation(val rule: String, val message: String)

const val VAL012 = "SPGPA-VAL012"
const val VAL013 = "SPGPA-VAL013"

private const val APPLICATION_DETAILS = "application_details"
private const val ASSESSMENT_DETAILS = "assessment_details"

/** The details must have no other fields than the ones in the OpenAPI document. */
private val strictJson = Json {
    serializersModule = flexSerializersModule
    ignoreUnknownKeys = false
}

/** The product group, then the product types of the group that have a section. */
private typealias SectionMap = Map<String, Set<String>>

/**
 * Validates the product types of a product application, and its application and assessment details.
 * The rules depend on [ProductApplicationRegistry].
 */
object ProductApplicationValidator {
    /** SPGPA-VAL012: the product types are a single product type, or an allowed combination. */
    fun validateCombination(types: List<ProductTypeRef>): List<Violation> {
        val businessIds = types.map { it.businessId }
        return buildList {
            if (businessIds.size != businessIds.toSet().size) {
                add(Violation(VAL012, "product_type_ids must not contain duplicates"))
            }
            if (!ProductApplicationRegistry.isAllowedCombination(businessIds.toSet())) {
                add(Violation(VAL012, "product_type_ids is not an allowed combination of product types"))
            }
        }
    }

    /** SPGPA-VAL013: the application details match the product types and are valid. */
    fun validateApplicationDetails(types: List<ProductTypeRef>, details: JsonElement?): List<Violation> {
        val expected = expectedSections(types) { it.application }
        if (details == null || details is JsonNull) {
            return if (expected.isEmpty()) emptyList() else listOf(required(APPLICATION_DETAILS, expected))
        }
        val decoded = decode<SpgpaApplicationDetails>(APPLICATION_DETAILS, details).getOrElse { return listOf(it) }
        val normal = decoded.automaticFrequencyContainment?.automaticFrequencyContainmentNormal
        return (compareSections(APPLICATION_DETAILS, expected, decoded.sections()) + equalPower("$APPLICATION_DETAILS.$FCR_GROUP.$FCR_NORMAL", normal))
            .map { Violation(VAL013, it) }
    }

    /** SPGPA-VAL013: the assessment details match the product types and are valid. */
    fun validateAssessmentDetails(types: List<ProductTypeRef>, details: JsonElement?): List<Violation> {
        if (details == null || details is JsonNull) return emptyList()
        val expected = expectedSections(types) { it.assessment }
        val decoded = decode<SpgpaAssessmentDetails>(ASSESSMENT_DETAILS, details).getOrElse { return listOf(it) }
        val normal = decoded.automaticFrequencyContainment?.automaticFrequencyContainmentNormal
        return (compareSections(ASSESSMENT_DETAILS, expected, decoded.sections()) + equalPower("$ASSESSMENT_DETAILS.$FCR_GROUP.$FCR_NORMAL", normal))
            .map { Violation(VAL013, it) }
    }

    /**
     * FCR-N has the same power in both directions. The other rules of the values are in the OpenAPI document, but
     * JSON Schema cannot compare two fields.
     */
    private fun equalPower(path: String, power: SpgpaActivePower?): List<String> =
        if (power != null && power.maximumActivePowerUp.compareTo(power.maximumActivePowerDown) != 0) {
            listOf("$path.maximum_active_power_up and maximum_active_power_down must be equal")
        } else {
            emptyList()
        }

    private fun required(root: String, expected: SectionMap) =
        Violation(VAL013, "$root is required for product type ${expected.values.flatten().joinToString()}")

    private fun expectedSections(
        types: List<ProductTypeRef>,
        hasSection: (ProductApplicationRegistry.Sections) -> Boolean,
    ): SectionMap =
        types
            .filter { hasSection(ProductApplicationRegistry.sectionsOf(it.businessId)) }
            .groupBy({ it.group }, { it.businessId })
            .mapValues { it.value.toSet() }

    private fun SpgpaApplicationDetails.sections(): SectionMap = buildMap {
        automaticFrequencyContainment?.let { fcr ->
            put(
                FCR_GROUP,
                setOfNotNull(
                    FCR_NORMAL.takeIf { fcr.automaticFrequencyContainmentNormal != null },
                    FCR_DISTURBANCE.takeIf { fcr.automaticFrequencyContainmentDisturbance != null },
                ),
            )
        }
        manualFrequencyRestoration?.let { mfrr ->
            put(MFRR_GROUP, setOfNotNull(MFRR.takeIf { mfrr.manualFrequencyRestoration != null }))
        }
    }

    private fun SpgpaAssessmentDetails.sections(): SectionMap = buildMap {
        automaticFrequencyContainment?.let { fcr ->
            put(
                FCR_GROUP,
                setOfNotNull(
                    FCR_NORMAL.takeIf { fcr.automaticFrequencyContainmentNormal != null },
                    FCR_DISTURBANCE.takeIf { fcr.automaticFrequencyContainmentDisturbance != null },
                ),
            )
        }
    }

    /** A group or section is present if, and only if, a product type that has it is applied for. */
    private fun compareSections(root: String, expected: SectionMap, present: SectionMap): List<String> = buildList {
        for ((group, types) in expected) {
            val presentTypes = present[group]
            if (presentTypes == null) {
                add("$root.$group is required for product type ${types.joinToString()}")
            } else {
                (types - presentTypes).forEach { add("$root.$group.$it is required for product type $it") }
            }
        }
        for ((group, types) in present) {
            val expectedTypes = expected[group]
            if (expectedTypes == null) {
                add("$root.$group is not allowed without a product type of the group")
            } else {
                (types - expectedTypes).forEach { add("$root.$group.$it is not allowed without product type $it") }
            }
        }
    }

    private inline fun <reified T> decode(root: String, element: JsonElement): Either<Violation, T> =
        try {
            strictJson.decodeFromJsonElement<T>(element).right()
        } catch (e: IllegalArgumentException) {
            // serialization errors are illegal argument exceptions, as are numbers that cannot be read
            Violation(VAL013, "$root is not valid: ${e.message.orEmpty().replace(Regex("""'[\w.]*\.(\w+)'"""), "'$1'")}").left()
        }
}
