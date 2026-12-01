package no.elhub.flex.api.model.dto.generated.models

import java.math.BigDecimal
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The maximum active power applied for per regulation direction, in the section of a product in the
 * FCR application details. At least one of the directions is required.
 */
@Serializable
public data class SpgpaFcrMaximumActivePower(
  /**
   * The maximum active power applied for in regulation direction up. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_up")
  public val maximumActivePowerUp: BigDecimal? = null,
  /**
   * The maximum active power applied for in regulation direction down. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_down")
  public val maximumActivePowerDown: BigDecimal? = null,
)
