package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Boolean
import kotlin.Long
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Notification about an event happening in the system.
 */
@Serializable
public data class NotificationResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Whether the notification was acknowledged by the target user.
   */
  @SerialName("acknowledged")
  @get:NotNull
  public val acknowledged: Boolean,
  /**
   * Reference to the event notified by this resource.
   */
  @SerialName("event_id")
  @get:NotNull
  public val eventId: Long,
  /**
   * Reference to the party concerned by this notification.
   */
  @SerialName("party_id")
  @get:NotNull
  public val partyId: Long,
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
   * Response schema - Event happening in the system.
   */
  @SerialName("event")
  @get:Valid
  public val event: EventResponse? = null,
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
  @SerialName("party")
  @get:Valid
  public val party: PartyResponse? = null,
)
