package no.elhub.flex.api.model.dto.generated.models

import java.math.BigDecimal
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The section of FCR-N in the FCR assessment details. It is required if and only if FCR-N is in
 * `product_type_ids`. Both directions are required and must be equal.
 */
@Serializable
public data class SpgpaAssessmentDetailsFcrN(
  /**
   * The maximum active power approved in regulation direction up. Stored in kilowatts.
   */
  @Contextual
  @SerialName("approved_maximum_active_power_up")
  public val approvedMaximumActivePowerUp: BigDecimal,
  /**
   * The maximum active power approved in regulation direction down. Stored in kilowatts. Must be
   * equal to `approved_maximum_active_power_up`.
   */
  @Contextual
  @SerialName("approved_maximum_active_power_down")
  public val approvedMaximumActivePowerDown: BigDecimal,
)
