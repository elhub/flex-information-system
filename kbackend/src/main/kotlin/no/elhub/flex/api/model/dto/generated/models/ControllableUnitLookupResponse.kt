package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema for controllable unit lookup operations
 */
@Serializable
public data class ControllableUnitLookupResponse(
  /**
   * The accounting point behind which the controllable units are located.
   */
  @SerialName("accounting_point")
  @get:NotNull
  @get:Valid
  public val accountingPoint: ControllableUnitLookupResponseAccountingPoint,
  /**
   * The end user on the accounting point where the controllable units are located.
   */
  @SerialName("end_user")
  @get:NotNull
  @get:Valid
  public val endUser: ControllableUnitLookupResponseEndUser,
  /**
   * The controllable units that were found for the given end user or accounting point.
   */
  @SerialName("controllable_units")
  @get:NotNull
  @get:Valid
  public val controllableUnits: List<ControllableUnitLookupResponseControllableUnits>,
)
