package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Maximum active power in both regulation directions, in kilowatts.
 */
@Serializable
public data class SpgpaActivePower(
  /**
   * The maximum active power in regulation direction up. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_up")
  @get:NotNull
  @get:DecimalMin(
    value = "0",
    inclusive = true,
  )
  @get:DecimalMax(
    value = "999999.999",
    inclusive = true,
  )
  public val maximumActivePowerUp: BigDecimal,
  /**
   * The maximum active power in regulation direction down. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_down")
  @get:NotNull
  @get:DecimalMin(
    value = "0",
    inclusive = true,
  )
  @get:DecimalMax(
    value = "999999.999",
    inclusive = true,
  )
  public val maximumActivePowerDown: BigDecimal,
)
