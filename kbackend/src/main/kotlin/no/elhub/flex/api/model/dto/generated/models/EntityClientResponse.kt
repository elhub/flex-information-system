package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Client linked to an entity for JWT grant authentication methods.
 */
@Serializable
public data class EntityClientResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the entity that this client is attached to.
   */
  @SerialName("entity_id")
  @get:NotNull
  public val entityId: Long,
  /**
   * Name of the client.
   */
  @SerialName("name")
  @get:Size(max = 256)
  public val name: String? = null,
  /**
   * The identifier of the entity.
   */
  @SerialName("client_id")
  public val clientId: String? = null,
  /**
   * Reference to the party this client allows to assume. A null value means the client cannot
   * assume any party.
   */
  @SerialName("party_id")
  public val partyId: Long? = null,
  /**
   * List of scopes granted to the user when it logs in as an entity or when it acts as the party.
   * When assuming a party through party membership, the least privileged set of scopes will be kept.
   * Scopes are inspired from OAuth 2.0 and allow refinement of access control and privilege
   * delegation mechanisms.
   */
  @SerialName("scopes")
  @get:NotNull
  public val scopes: List<AuthScope>,
  /**
   * The public key of the entity (X.509 SubjectPublicKeyInfo). For use with JWT grant
   * authentication method.
   */
  @SerialName("public_key")
  @get:Pattern(regexp =
      "^-----BEGIN PUBLIC KEY-----\\nMIIB[-A-Za-z0-9+/\\n]*={0,3}\\n-----END PUBLIC KEY-----${'$'}")
  public val publicKey: String? = null,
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
