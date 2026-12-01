package no.elhub.flex.api.model.dto.generated.models

import java.math.BigDecimal
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The section of FCR-N in the FCR application details. It is required if and only if the product
 * type automatic_frequency_containment (FCR-N) is in `product_type_ids`. FCR-N is symmetric, so both
 * directions are required and must be equal.
 */
@Serializable
public data class SpgpaApplicationDetailsFcrN(
  /**
   * The maximum active power applied for in regulation direction up. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_up")
  public val maximumActivePowerUp: BigDecimal,
  /**
   * The maximum active power applied for in regulation direction down. Stored in kilowatts. Must be
   * equal to `maximum_active_power_up`.
   */
  @Contextual
  @SerialName("maximum_active_power_down")
  public val maximumActivePowerDown: BigDecimal,
)
