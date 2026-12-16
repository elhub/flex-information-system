package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import kotlin.collections.List
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class GeojsonPoint(
  @SerialName("type")
  @get:NotNull
  public val type: GeojsonPointType,
  /**
   * [longitude, latitude] in decimal degrees (WGS84)
   */
  @SerialName("coordinates")
  @get:NotNull
  @get:Size(
    min = 2,
    max = 2,
  )
  public val coordinates: List<@Contextual BigDecimal>,
)
