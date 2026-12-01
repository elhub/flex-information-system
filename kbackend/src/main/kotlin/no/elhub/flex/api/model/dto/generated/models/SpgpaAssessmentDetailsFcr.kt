package no.elhub.flex.api.model.dto.generated.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Assessment details for Frequency Containment Reserve (FCR), with `kind` =
 * automatic_frequency_containment. It answers `spgpa_application_details_fcr`, with the same sections
 * present.
 */
@SerialName("automatic_frequency_containment")
@Serializable
public data class SpgpaAssessmentDetailsFcr(
  /**
   * The section of FCR-N in the FCR assessment details. It is required if and only if FCR-N is in
   * `product_type_ids`. Both directions are required and must be equal.
   */
  @SerialName("fcr_n")
  public val fcrN: SpgpaAssessmentDetailsFcrN? = null,
  /**
   * The section of FCR-D in the FCR assessment details. It is required if and only if FCR-D is in
   * `product_type_ids`. At least one of the directions is required.
   */
  @SerialName("fcr_d")
  public val fcrD: SpgpaAssessmentDetailsFcrD? = null,
) : SpgpaAssessmentDetails
