package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import kotlin.Int
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class ServiceProvidingGroupPowerPerSubstationResponseTechnicalResource(
  @SerialName("count")
  public val count: Int? = null,
  @SerialName("maximum_active_power")
  @get:Valid
  public val maximumActivePower: NumericAggregation? = null,
)
