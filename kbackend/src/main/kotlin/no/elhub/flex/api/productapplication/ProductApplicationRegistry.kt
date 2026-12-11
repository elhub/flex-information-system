package no.elhub.flex.api.productapplication

/** A product type as the validation of product applications sees it. */
data class ProductTypeRef(val id: Long, val businessId: String, val group: String)

/**
 * Which product types have product-specific details in a product application, and which sets of product
 * types can be applied for together.
 *
 * The structure of the details is in the OpenAPI components `spgpa_application_details` and
 * `spgpa_assessment_details`. Changing which product types can be combined does not change that structure.
 */
object ProductApplicationRegistry {
    const val FCR_GROUP = "automatic_frequency_containment"
    const val FCR_NORMAL = "automatic_frequency_containment_normal"
    const val FCR_DISTURBANCE = "automatic_frequency_containment_disturbance"
    const val MFRR_GROUP = "manual_frequency_restoration"
    const val MFRR = "manual_frequency_restoration"

    /** The details objects that have a section for a product type. */
    data class Sections(val application: Boolean, val assessment: Boolean)

    private val noSections = Sections(application = false, assessment = false)

    private val sections = mapOf(
        FCR_NORMAL to Sections(application = true, assessment = true),
        FCR_DISTURBANCE to Sections(application = true, assessment = true),
        MFRR to Sections(application = true, assessment = false),
    )

    /** The sets of product types that can be applied for together, besides any single product type. */
    private val allowedCombinations: Set<Set<String>> = setOf(
        setOf(FCR_NORMAL, FCR_DISTURBANCE),
    )

    fun sectionsOf(businessId: String): Sections = sections[businessId] ?: noSections

    /** A single product type is always allowed, and so is any subset of an allowed combination. */
    fun isAllowedCombination(businessIds: Set<String>): Boolean =
        businessIds.size <= 1 || allowedCombinations.any { it.containsAll(businessIds) }
}
