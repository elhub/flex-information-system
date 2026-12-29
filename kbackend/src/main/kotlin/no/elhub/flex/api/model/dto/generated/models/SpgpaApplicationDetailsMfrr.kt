package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Application details of the group Manual Frequency Restoration.
 */
@Serializable
public data class SpgpaApplicationDetailsMfrr(
  /**
   * Application details of the product type Manual Frequency Restoration.
   */
  @SerialName("manual_frequency_restoration")
  @get:Valid
  public val manualFrequencyRestoration: SpgpaApplicationDetailsMfrrSection? = null,
)
