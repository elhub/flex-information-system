package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - The relation between a party and entity.
 */
@Serializable
public data class PartyMembershipResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the party that the membership links to an entity.
   */
  @SerialName("party_id")
  @get:NotNull
  public val partyId: Long,
  /**
   * Reference to the entity that the party represents.
   */
  @SerialName("entity_id")
  @get:NotNull
  public val entityId: Long,
  /**
   * List of scopes granted to the entity when it acts as the party. Scopes are inspired from OAuth
   * 2.0 and allow refinement of access control and privilege delegation mechanisms.
   */
  @SerialName("scopes")
  @get:NotNull
  public val scopes: List<AuthScope>,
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
  /**
   * Response schema - Entity - Natural or legal person
   *
   * An entity is a natural or legal person that can be a party in the Flexibility Information
   * System.
   *
   * Example entity types:
   *
   * * Person
   * * Organisation
   */
  @SerialName("entity")
  @get:Valid
  public val entity: EntityResponse? = null,
  /**
   * Response schema - Personal settings of an entity for its membership of a party.
   * One record exists per party membership and is created together with it.
   */
  @SerialName("setting")
  @get:Valid
  public val setting: PartyMembershipSettingResponse? = null,
)
