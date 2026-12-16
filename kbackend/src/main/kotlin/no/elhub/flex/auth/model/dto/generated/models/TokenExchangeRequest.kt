package no.elhub.flex.auth.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Token exchange body
 */
@Serializable
public data class TokenExchangeRequest(
  /**
   * The grant type of the request signals which step of the login process we want to use.
   */
  @SerialName("grant_type")
  @get:NotNull
  public val grantType: TokenExchangeRequestGrantType,
  /**
   * The token to exchange, obtained during the preceding authentication step.
   */
  @SerialName("actor_token")
  @get:NotNull
  public val actorToken: String,
  /**
   * The type of the token to exchange. Always JWT.
   */
  @SerialName("actor_token_type")
  @get:NotNull
  public val actorTokenType: TokenExchangeRequestActorTokenType,
  /**
   * The party the client wants to assume.
   */
  @SerialName("scope")
  @get:NotNull
  @get:Pattern(regexp = "assume:party:[0-9]+")
  public val scope: String,
)
