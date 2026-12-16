package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Membership relation of controllable unit in service providing group
 */
@Serializable
public data class ServiceProvidingGroupMembershipResponse(
  /**
   * Unique surrogate key.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the controllable unit this relation links to a service providing group.
   */
  @SerialName("controllable_unit_id")
  @get:NotNull
  public val controllableUnitId: Long,
  /**
   * Reference to the service providing group this relation links to a controllable unit.
   */
  @SerialName("service_providing_group_id")
  @get:NotNull
  public val serviceProvidingGroupId: Long,
  /**
   * The date from which the relation between the controllable unit and the service providing group
   * is valid. Midnight aligned on Norwegian timezone.
   */
  @SerialName("valid_from")
  @get:NotNull
  public val validFrom: Instant,
  /**
   * The date until which the relation between the controllable unit and the service providing group
   * is valid. Midnight aligned on Norwegian timezone.
   */
  @SerialName("valid_to")
  public val validTo: Instant? = null,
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
   * Response schema - Group of controllable units
   */
  @SerialName("service_providing_group")
  @get:Valid
  public val serviceProvidingGroup: ServiceProvidingGroupResponse? = null,
)
