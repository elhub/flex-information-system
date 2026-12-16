package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The response of the procuring system operator, keyed by product group and then by product type.
 */
@Serializable
public data class SpgpaAssessmentDetails(
  /**
   * Assessment of the group Automatic Frequency Containment by the procuring system operator.
   */
  @SerialName("automatic_frequency_containment")
  @get:Valid
  public val automaticFrequencyContainment: SpgpaAssessmentDetailsFcr? = null,
)
