package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.Size
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * What the service provider applies for, keyed by product group and then by product type. A group
 * is present if and only if one of its product types is applied for.
 */
@Serializable
public data class SpgpaApplicationDetails(
  @SerialName("additional_information")
  @get:Size(max = 512)
  public val additionalInformation: String? = null,
  /**
   * Application details of the group Automatic Frequency Containment. The sections are present if
   * and only if the matching product type is applied for.
   */
  @SerialName("automatic_frequency_containment")
  @get:Valid
  public val automaticFrequencyContainment: SpgpaApplicationDetailsFcr? = null,
  /**
   * Application details of the group Manual Frequency Restoration.
   */
  @SerialName("manual_frequency_restoration")
  @get:Valid
  public val manualFrequencyRestoration: SpgpaApplicationDetailsMfrr? = null,
)
