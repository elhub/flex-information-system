package no.elhub.flex.api.model.dto.generated.models

import java.math.BigDecimal
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Maximum active power in both regulation directions, in kilowatts. Both directions are required,
 * use 0 for a direction that is not offered.
 */
@Serializable
public data class SpgpaActivePower(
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
)
