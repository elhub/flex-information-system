package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.String
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Party - history
 */
@Serializable
public data class PartyHistoryResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * The business identifier of the party. Format depends on `business_id_type`.
   */
  @SerialName("business_id")
  @get:NotNull
  public val businessId: String,
  /**
   * The type of the business identifier.
   */
  @SerialName("business_id_type")
  @get:NotNull
  public val businessIdType: PartyBusinessIdType,
  /**
   * Reference to the entity that is the parent of the party.
   */
  @SerialName("entity_id")
  @get:NotNull
  public val entityId: Long,
  /**
   * Name of the party. Maximum 128 characters.
   */
  @SerialName("name")
  @get:NotNull
  public val name: String,
  /**
   * The role of the party. Currently maps to 1:1 to `type`. E.g. system_operator, service_provider.
   */
  @SerialName("role")
  @get:NotNull
  public val role: PartyRole,
  /**
   * The type of the party, e.g SystemOperator, ServiceProvider
   */
  @SerialName("type")
  @get:NotNull
  public val type: PartyType,
  /**
   * The status of the party.
   */
  @SerialName("status")
  @get:NotNull
  public val status: PartyStatus,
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
   * Reference to the resource that was updated.
   */
  @SerialName("party_id")
  @get:NotNull
  public val partyId: Long,
  /**
   * The identity that updated the resource when it was replaced.
   */
  @SerialName("replaced_by")
  public val replacedBy: Long? = null,
  /**
   * When the resource was replaced in the system.
   */
  @SerialName("replaced_at")
  public val replacedAt: Instant? = null,
)
