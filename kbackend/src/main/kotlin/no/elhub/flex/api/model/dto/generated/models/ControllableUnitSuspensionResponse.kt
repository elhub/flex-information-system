package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - The relation allowing an impacted system operator to temporarily suspend a
 * controllable unit.
 */
@Serializable
public data class ControllableUnitSuspensionResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the suspended controllable unit.
   */
  @SerialName("controllable_unit_id")
  @get:NotNull
  public val controllableUnitId: Long,
  /**
   * Reference to the impacted system operator suspending the controllable unit.
   */
  @SerialName("impacted_system_operator_id")
  @get:NotNull
  public val impactedSystemOperatorId: Long,
  /**
   * The reason for the suspension.
   */
  @SerialName("reason")
  @get:NotNull
  public val reason: ControllableUnitSuspensionReason,
  /**
   * When the resource was recorded (created or updated) in the system.
   */
  @SerialName("recorded_at")
  public val recordedAt: Instant? = null,
  /**
   * The identity that recorded the resource.
   */
  @SerialName("recorded_by")
  public val recordedBy: Long? = null,
  /**
   * Response schema - Controllable unit
   */
  @SerialName("controllable_unit")
  @get:Valid
  public val controllableUnit: ControllableUnitResponse? = null,
  /**
   * Response schema - The body that interacts with the Flexibility Information System
   *
   * A party is the thing that is authorized to access or modify data in the Flexiblity Information
   * System.
   *
   * Example party types:
   *
   * * Service Provider
   * * System Operator
   * * End User
   */
  @SerialName("impacted_system_operator")
  @get:Valid
  public val impactedSystemOperator: PartyResponse? = null,
  /**
   * Embedded controllable_unit_suspension_comment
   */
  @SerialName("comment")
  @get:Valid
  public val comment: List<ControllableUnitSuspensionCommentResponse>? = null,
)
