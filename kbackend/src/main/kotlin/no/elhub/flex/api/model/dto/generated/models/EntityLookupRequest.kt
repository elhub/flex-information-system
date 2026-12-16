package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for entity lookup operations
 */
@Serializable
public data class EntityLookupRequest(
  /**
   * The business identifier of the entity. Email address or organisation number, according to
   * `business_id_type`.
   */
  @SerialName("business_id")
  @get:NotNull
  public val businessId: String,
  /**
   * The type of business identifier. For persons, `email`. For organisations, `org` (organisation
   * number, 9 digits).
   */
  @SerialName("business_id_type")
  @get:NotNull
  public val businessIdType: EntityLookupRequestBusinessIdType,
  /**
   * Name of the entity.
   */
  @SerialName("name")
  @get:NotNull
  public val name: String,
  /**
   * The type of the entity.
   */
  @SerialName("type")
  @get:NotNull
  public val type: EntityLookupRequestType,
)
