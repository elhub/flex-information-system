package no.elhub.flex.api.serviceprovidinggroupproductapplication

const val MFRR_BUSINESS_ID = "manual_frequency_restoration"
const val FCR_N_BUSINESS_ID = "automatic_frequency_containment"
const val FCR_D_BUSINESS_ID = "automatic_frequency_containment_disturbance"

/**
 * The shape of the product-specific details of an application, which depends on the product types applied for.
 *
 * The [kind] is the discriminator of the details, the [productTypes] are the business IDs of the product types that
 * can be in one application with this variant (any non-empty subset), and [hasAssessment] tells whether the
 * procuring system operator can respond with assessment details.
 *
 * Product types that are in no variant have no product-specific details, and can only be applied for alone.
 */
enum class ProductVariant(
    val kind: String,
    val productTypes: Set<String>,
    val hasAssessment: Boolean,
) {
    MFRR("manual_frequency_restoration", setOf(MFRR_BUSINESS_ID), hasAssessment = false),
    FCR("automatic_frequency_containment", setOf(FCR_N_BUSINESS_ID, FCR_D_BUSINESS_ID), hasAssessment = true),
    ;

    companion object {
        /** The variant that all the [productTypes] belong to, or null if there is none. */
        fun of(productTypes: Set<String>): ProductVariant? =
            productTypes.takeIf { it.isNotEmpty() }?.let { types -> entries.firstOrNull { variant -> types.all { it in variant.productTypes } } }
    }
}

/** SPGPA-VAL012: the product types of an application are all of one variant, unless there is only one. */
fun checkProductTypeCombination(productTypeIds: List<Long>, businessIds: Collection<String>): List<String> =
    when {
        productTypeIds.isEmpty() -> listOf("product_type_ids must not be empty")

        productTypeIds.distinct().size != productTypeIds.size -> listOf("product_type_ids must not contain duplicates")

        productTypeIds.size == 1 -> emptyList()

        ProductVariant.of(businessIds.toSet()) == null ->
            listOf("product_type_ids is not an allowed combination of product types (${businessIds.sorted().joinToString(", ")})")

        else -> emptyList()
    }
