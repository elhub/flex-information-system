package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The controllable units that were found for the given end user or accounting point.
 */
@Serializable
public data class ControllableUnitLookupResponseControllableUnits(
  /**
   * The surrogate key of the controllable unit.
   */
  @SerialName("id")
  @get:NotNull
  public val id: Long,
  /**
   * The business ID of the controllable unit.
   */
  @SerialName("business_id")
  @get:NotNull
  public val businessId: String,
  /**
   * The name of the controllable unit.
   */
  @SerialName("name")
  @get:NotNull
  public val name: String,
  /**
   * The technical resources belonging to the controllable unit.
   */
  @SerialName("technical_resources")
  @get:NotNull
  @get:Valid
  public val technicalResources: List<ControllableUnitLookupResponseTechnicalResources>,
)
