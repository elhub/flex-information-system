package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The technical resources belonging to the controllable unit.
 */
@Serializable
public data class ControllableUnitLookupResponseTechnicalResources(
  /**
   * The surrogate key of the technical resource.
   */
  @SerialName("id")
  @get:NotNull
  public val id: Long,
  /**
   * The name of the technical resource.
   */
  @SerialName("name")
  @get:NotNull
  public val name: String,
)
