package no.elhub.flex.api.model.dto.generated.models

import java.math.BigDecimal
import kotlin.String
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Application details of the product type Manual Frequency Restoration.
 */
@Serializable
public data class SpgpaApplicationDetailsMfrrSection(
  /**
   * The maximum active power in regulation direction up. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_up")
  public val maximumActivePowerUp: BigDecimal,
  /**
   * The maximum active power in regulation direction down. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_down")
  public val maximumActivePowerDown: BigDecimal,
  @SerialName("ramping_capability")
  public val rampingCapability: SpgpaApplicationDetailsMfrrSectionRampingCapability,
  @SerialName("ramping_description")
  public val rampingDescription: String,
)
