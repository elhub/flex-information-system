package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.Pattern
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Event happening in the system.
 */
@Serializable
public data class EventResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * The version of the CloudEvents specification followed by the resource.
   */
  @SerialName("specversion")
  public val specversion: String? = null,
  /**
   * The time at which the event was generated.
   */
  @SerialName("time")
  public val time: Instant? = null,
  /**
   * The type of the event.
   */
  @SerialName("type")
  @get:Pattern(regexp = "^no.elhub.flex.")
  public val type: String? = null,
  /**
   * The URI of the resource concerned by the event.
   */
  @SerialName("source")
  @get:Pattern(regexp = "^(\\/([a-z][a-z_]*|[0-9]+))+${'$'}")
  public val source: String? = null,
  /**
   * The URI of the specific subject of the event within the resource pointed by `source`.
   */
  @SerialName("subject")
  public val subject: String? = null,
  @SerialName("data")
  @get:Valid
  public val `data`: EventData? = null,
  /**
   * Embedded notification
   */
  @SerialName("notification")
  @get:Valid
  public val notification: List<NotificationResponse>? = null,
)
