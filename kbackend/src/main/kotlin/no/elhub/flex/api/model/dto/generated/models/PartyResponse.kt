package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.String
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
@Serializable
public data class PartyResponse(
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
)
