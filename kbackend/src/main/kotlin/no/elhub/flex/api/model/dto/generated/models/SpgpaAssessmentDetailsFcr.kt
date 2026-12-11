package no.elhub.flex.api.model.dto.generated.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Assessment of the group Automatic Frequency Containment by the procuring system operator.
 */
@Serializable
public data class SpgpaAssessmentDetailsFcr(
  /**
   * Maximum active power in both regulation directions, in kilowatts. Both directions are required,
   * use 0 for a direction that is not offered.
   */
  @SerialName("automatic_frequency_containment_normal")
  public val automaticFrequencyContainmentNormal: SpgpaActivePower? = null,
  /**
   * Maximum active power in both regulation directions, in kilowatts. Both directions are required,
   * use 0 for a direction that is not offered.
   */
  @SerialName("automatic_frequency_containment_disturbance")
  public val automaticFrequencyContainmentDisturbance: SpgpaActivePower? = null,
)
