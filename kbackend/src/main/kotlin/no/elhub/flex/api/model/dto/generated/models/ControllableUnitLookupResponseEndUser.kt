package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The end user on the accounting point where the controllable units are located.
 */
@Serializable
public data class ControllableUnitLookupResponseEndUser(
  /**
   * The surrogate key of the end user.
   */
  @SerialName("id")
  @get:NotNull
  public val id: Long,
)
