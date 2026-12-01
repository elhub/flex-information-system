package no.elhub.flex.api.serviceprovidinggroupproductapplication

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

@Suppress("MagicNumber")
class ProductVariantTest :
    FunSpec({
        context("the variant of product types") {
            test("mFRR has the mFRR variant") {
                ProductVariant.of(setOf(MFRR_BUSINESS_ID)) shouldBe ProductVariant.MFRR
            }

            test("FCR-N, FCR-D and both have the FCR variant") {
                ProductVariant.of(setOf(FCR_N_BUSINESS_ID)) shouldBe ProductVariant.FCR
                ProductVariant.of(setOf(FCR_D_BUSINESS_ID)) shouldBe ProductVariant.FCR
                ProductVariant.of(setOf(FCR_N_BUSINESS_ID, FCR_D_BUSINESS_ID)) shouldBe ProductVariant.FCR
            }

            test("product types of different variants have none") {
                ProductVariant.of(setOf(MFRR_BUSINESS_ID, FCR_N_BUSINESS_ID)) shouldBe null
            }

            test("other product types have none") {
                ProductVariant.of(setOf("manual_congestion")) shouldBe null
                ProductVariant.of(setOf("manual_frequency_restoration_disruption")) shouldBe null
                ProductVariant.of(emptySet()) shouldBe null
            }

            test("the kind of FCR is the business ID of FCR-N") {
                ProductVariant.FCR.kind shouldBe FCR_N_BUSINESS_ID
                ProductVariant.MFRR.kind shouldBe MFRR_BUSINESS_ID
            }
        }

        // SPGPA-VAL012
        context("the combination of product types") {
            test("any product type can be applied for alone") {
                checkProductTypeCombination(listOf(1), listOf("manual_congestion")).shouldBeEmpty()
                checkProductTypeCombination(listOf(1), listOf(MFRR_BUSINESS_ID)).shouldBeEmpty()
                checkProductTypeCombination(listOf(1), listOf(FCR_D_BUSINESS_ID)).shouldBeEmpty()
            }

            test("FCR-N and FCR-D can be applied for together") {
                checkProductTypeCombination(listOf(1, 2), listOf(FCR_N_BUSINESS_ID, FCR_D_BUSINESS_ID)).shouldBeEmpty()
            }

            test("FCR cannot be combined with other product types") {
                checkProductTypeCombination(listOf(1, 2), listOf(FCR_N_BUSINESS_ID, MFRR_BUSINESS_ID)) shouldContainExactly
                    listOf("product_type_ids is not an allowed combination of product types ($FCR_N_BUSINESS_ID, $MFRR_BUSINESS_ID)")
            }

            test("other product types cannot be combined") {
                checkProductTypeCombination(listOf(1, 2), listOf("manual_congestion", "automatic_congestion")).size shouldBe 1
                checkProductTypeCombination(listOf(1, 2), listOf(MFRR_BUSINESS_ID, "manual_frequency_restoration_disruption")).size shouldBe 1
            }

            test("there must be at least one, without duplicates") {
                checkProductTypeCombination(emptyList(), emptyList()) shouldContainExactly listOf("product_type_ids must not be empty")
                checkProductTypeCombination(listOf(1, 1), listOf(FCR_N_BUSINESS_ID)) shouldContainExactly
                    listOf("product_type_ids must not contain duplicates")
            }
        }
    })
