package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import kotlin.Int
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Aggregated statistics on controllable units currently in the service providing group, including
 * count and maximum active power information (sum, average, min, max).
 */
@Serializable
public data class ServiceProvidingGroupSummaryResponseControllableUnit(
  @SerialName("count")
  public val count: Int? = null,
  @SerialName("maximum_active_power")
  @get:Valid
  public val maximumActivePower: NumericAggregation? = null,
  @SerialName("maximum_active_power_up")
  @get:Valid
  public val maximumActivePowerUp: NumericAggregation? = null,
  @SerialName("maximum_active_power_down")
  @get:Valid
  public val maximumActivePowerDown: NumericAggregation? = null,
)
