package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import kotlin.Long
import kotlin.String
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Notice to users about various issues or actions expected from them.
 */
@Serializable
public data class NoticeResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * The status of the notice.
   */
  @SerialName("status")
  @get:NotNull
  public val status: NoticeStatus,
  /**
   * Reference to the party targeted by the notice.
   */
  @SerialName("party_id")
  public val partyId: Long? = null,
  /**
   * The type of the notice.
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
  @SerialName("data")
  @get:Valid
  public val `data`: NoticeData? = null,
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
