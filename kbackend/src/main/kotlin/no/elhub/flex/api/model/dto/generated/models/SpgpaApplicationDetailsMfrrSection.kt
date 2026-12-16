package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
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
  @SerialName("ramping_capability")
  @get:NotNull
  public val rampingCapability: SpgpaApplicationDetailsMfrrSectionRampingCapability,
  @SerialName("ramping_description")
  @get:NotNull
  @get:Size(min = 1)
  public val rampingDescription: String,
)
