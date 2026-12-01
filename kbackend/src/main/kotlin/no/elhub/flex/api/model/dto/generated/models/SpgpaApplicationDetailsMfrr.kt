package no.elhub.flex.api.model.dto.generated.models

import java.math.BigDecimal
import kotlin.String
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Application details for Manual Frequency Restoration (mFRR), with `kind` =
 * manual_frequency_restoration. Answered by no assessment variant for now.
 */
@SerialName("manual_frequency_restoration")
@Serializable
public data class SpgpaApplicationDetailsMfrr(
  /**
   * The maximum active power applied for in regulation direction up. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_up")
  public val maximumActivePowerUp: BigDecimal,
  /**
   * The maximum active power applied for in regulation direction down. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_down")
  public val maximumActivePowerDown: BigDecimal,
  /**
   * Whether the service providing group can ramp in accordance with the product requirements during
   * both activation and deactivation.
   */
  @SerialName("ramping_capability")
  public val rampingCapability: SpgpaApplicationDetailsMfrrRampingCapability,
  /**
   * Free text description of ramping details.
   */
  @SerialName("ramping_description")
  public val rampingDescription: String,
  /**
   * Free text field for extra information about the application if needed (bidding periods,
   * unavailabilities, etc).
   */
  @SerialName("additional_information")
  public val additionalInformation: String? = null,
) : SpgpaApplicationDetails
