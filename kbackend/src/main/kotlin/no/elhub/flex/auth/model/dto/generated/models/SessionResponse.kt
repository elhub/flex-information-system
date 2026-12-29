package no.elhub.flex.auth.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import kotlin.Int
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Session response
 */
@Serializable
public data class SessionResponse(
  /**
   * The entity associated to the user.
   */
  @SerialName("entity_id")
  @get:NotNull
  public val entityId: Int,
  /**
   * The name of the entity associated to the user.
   */
  @SerialName("entity_name")
  @get:NotNull
  public val entityName: String,
  /**
   * The expiration time in Unix time of the access token of the session. When expired, call
   * `/refresh` to get a new one.
   */
  @SerialName("exp")
  @get:NotNull
  public val exp: Int,
  /**
   * The party assumed by the user.
   */
  @SerialName("party_id")
  public val partyId: Int? = null,
  /**
   * The name of the party assumed by the user.
   */
  @SerialName("party_name")
  public val partyName: String? = null,
  /**
   * The auth role in the Flexibility Information System
   */
  @SerialName("role")
  @get:NotNull
  public val role: FlexRole,
)
