package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for create operations - Client linked to an entity for JWT grant authentication
 * methods.
 */
@Serializable
public data class EntityClientCreateRequest(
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
)
