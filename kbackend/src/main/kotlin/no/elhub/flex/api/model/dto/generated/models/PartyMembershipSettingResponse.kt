package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Boolean
import kotlin.Long
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Personal settings of an entity for its membership of a party.
 * One record exists per party membership and is created together with it.
 */
@Serializable
public data class PartyMembershipSettingResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the party membership that the settings belong to.
   */
  @SerialName("party_membership_id")
  @get:NotNull
  public val partyMembershipId: Long,
  /**
   * Whether the entity wants to receive email notifications on behalf of the party.
   */
  @SerialName("email_notifications_enabled")
  @get:NotNull
  public val emailNotificationsEnabled: Boolean,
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
   * Response schema - The relation between a party and entity.
   */
  @SerialName("party_membership")
  @get:Valid
  public val partyMembership: PartyMembershipResponse? = null,
)
