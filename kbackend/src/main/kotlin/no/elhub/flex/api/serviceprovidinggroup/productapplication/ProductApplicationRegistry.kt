package no.elhub.flex.api.serviceprovidinggroup.productapplication

/** A product type as the validation of product applications sees it. */
data class ProductTypeRef(val id: Long, val businessId: String, val group: String)

/** The product groups that have product types that can be applied for. */
enum class ProductGroup(val id: String) {
    FCR("automatic_frequency_containment"),
    MFRR("manual_frequency_restoration"),
}

/** The product types that can be applied for, which are the ones with application details. */
enum class ApplicationProductType(val businessId: String, val group: ProductGroup, val hasAssessment: Boolean) {
    FCR_NORMAL("automatic_frequency_containment_normal", ProductGroup.FCR, hasAssessment = true),
    FCR_DISTURBANCE("automatic_frequency_containment_disturbance", ProductGroup.FCR, hasAssessment = true),
    MFRR("manual_frequency_restoration", ProductGroup.MFRR, hasAssessment = false),
    ;

    companion object {
        fun of(businessId: String): ApplicationProductType? = entries.find { it.businessId == businessId }
    }
}

/**
 * Which product types have product-specific details in a product application, and which sets of product
 * types can be applied for together.
 *
 * The structure of the details is in the OpenAPI components `spgpa_application_details` and
 * `spgpa_assessment_details`. Changing which product types can be combined does not change that structure.
 */
object ProductApplicationRegistry {
    /** The sets of product types that can be applied for together, besides any single product type. */
    private val allowedCombinations: Set<Set<String>> = setOf(
        setOf(ApplicationProductType.FCR_NORMAL.businessId, ApplicationProductType.FCR_DISTURBANCE.businessId),
    )

    /** A single product type is always allowed, and so is any subset of an allowed combination. */
    fun isAllowedCombination(businessIds: Set<String>): Boolean =
        businessIds.size <= 1 || allowedCombinations.any { it.containsAll(businessIds) }
}
