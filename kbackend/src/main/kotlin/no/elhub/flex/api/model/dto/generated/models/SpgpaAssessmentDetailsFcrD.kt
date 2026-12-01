package no.elhub.flex.api.model.dto.generated.models

import java.math.BigDecimal
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The section of FCR-D in the FCR assessment details. It is required if and only if FCR-D is in
 * `product_type_ids`. At least one of the directions is required.
 */
@Serializable
public data class SpgpaAssessmentDetailsFcrD(
  /**
   * The maximum active power approved in regulation direction up. Stored in kilowatts.
   */
  @Contextual
  @SerialName("approved_maximum_active_power_up")
  public val approvedMaximumActivePowerUp: BigDecimal? = null,
  /**
   * The maximum active power approved in regulation direction down. Stored in kilowatts.
   */
  @Contextual
  @SerialName("approved_maximum_active_power_down")
  public val approvedMaximumActivePowerDown: BigDecimal? = null,
)
