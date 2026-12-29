package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Entity - Natural or legal person
 *
 * An entity is a natural or legal person that can be a party in the Flexibility Information System.
 *
 * Example entity types:
 *
 * * Person
 * * Organisation
 */
@Serializable
public data class EntityResponse(
  /**
   * Unique surrogate identifier.
   *
   * Note:
   * This is a Primary Key.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * The business identifier of the entity. Format depends on `business_id_type`.
   */
  @SerialName("business_id")
  @get:NotNull
  public val businessId: String,
  /**
   * The type of the business identifier.
   */
  @SerialName("business_id_type")
  @get:NotNull
  public val businessIdType: EntityBusinessIdType,
  /**
   * Name of the entity. Maximum 128 characters.
   */
  @SerialName("name")
  @get:NotNull
  public val name: String,
  /**
   * The type of the entity, e.g Person, Organisation
   */
  @SerialName("type")
  @get:NotNull
  public val type: EntityType,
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
   * Embedded entity_client
   */
  @SerialName("client")
  @get:Valid
  public val client: List<EntityClientResponse>? = null,
  /**
   * Embedded party
   */
  @SerialName("party")
  @get:Valid
  public val party: List<PartyResponse>? = null,
  /**
   * Embedded party_membership
   */
  @SerialName("party_membership")
  @get:Valid
  public val partyMembership: List<PartyMembershipResponse>? = null,
  /**
   * Embedded identity
   */
  @SerialName("identity")
  @get:Valid
  public val identity: List<IdentityResponse>? = null,
)
