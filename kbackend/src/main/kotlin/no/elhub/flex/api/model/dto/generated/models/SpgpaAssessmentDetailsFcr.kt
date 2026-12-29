package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Assessment of the group Automatic Frequency Containment by the procuring system operator.
 */
@Serializable
public data class SpgpaAssessmentDetailsFcr(
  /**
   * Maximum active power in both regulation directions, in kilowatts.
   */
  @SerialName("automatic_frequency_containment_normal")
  @get:Valid
  public val automaticFrequencyContainmentNormal: SpgpaActivePower? = null,
  /**
   * Maximum active power in both regulation directions, in kilowatts.
   */
  @SerialName("automatic_frequency_containment_disturbance")
  @get:Valid
  public val automaticFrequencyContainmentDisturbance: SpgpaActivePower? = null,
)
