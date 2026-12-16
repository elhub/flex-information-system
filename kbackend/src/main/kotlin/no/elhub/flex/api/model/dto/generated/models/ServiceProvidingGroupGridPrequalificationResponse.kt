package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Grid prequalification for service providing group
 */
@Serializable
public data class ServiceProvidingGroupGridPrequalificationResponse(
  /**
   * Unique surrogate key.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the service providing group whose grid prequalification is tracked by the current
   * resource.
   */
  @SerialName("service_providing_group_id")
  @get:NotNull
  public val serviceProvidingGroupId: Long,
  /**
   * Reference to the `party` that is the impacted system operator.
   */
  @SerialName("impacted_system_operator_id")
  @get:NotNull
  public val impactedSystemOperatorId: Long,
  /**
   * The status of the grid prequalification for this service providing group.
   */
  @SerialName("status")
  @get:NotNull
  public val status: ServiceProvidingGroupGridPrequalificationStatus,
  /**
   * When the current grid prequalification was last approved.
   */
  @SerialName("prequalified_at")
  public val prequalifiedAt: Instant? = null,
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
   * Embedded service_providing_group_grid_prequalification_substation_power
   */
  @SerialName("substation_power")
  @get:Valid
  public val substationPower:
      List<ServiceProvidingGroupGridPrequalificationSubstationPowerResponse>? = null,
  /**
   * Response schema - Group of controllable units
   */
  @SerialName("service_providing_group")
  @get:Valid
  public val serviceProvidingGroup: ServiceProvidingGroupResponse? = null,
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
   * Embedded service_providing_group_grid_prequalification_comment
   */
  @SerialName("comment")
  @get:Valid
  public val comment: List<ServiceProvidingGroupGridPrequalificationCommentResponse>? = null,
)
