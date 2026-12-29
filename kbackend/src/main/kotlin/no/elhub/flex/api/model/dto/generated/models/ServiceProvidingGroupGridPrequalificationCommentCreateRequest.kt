package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for create operations - Comment made by a party involved in a service providing
 * group grid prequalification.
 */
@Serializable
public data class ServiceProvidingGroupGridPrequalificationCommentCreateRequest(
  /**
   * Reference to the service providing group grid prequalification.
   */
  @SerialName("service_providing_group_grid_prequalification_id")
  @get:NotNull
  public val serviceProvidingGroupGridPrequalificationId: Long,
  /**
   * The level of visibility of the comment.
   */
  @SerialName("visibility")
  @get:NotNull
  public val visibility: ServiceProvidingGroupGridPrequalificationCommentVisibility =
      ServiceProvidingGroupGridPrequalificationCommentVisibility.SAME_PARTY,
  /**
   * Free text content of the comment.
   */
  @SerialName("content")
  @get:NotNull
  @get:Size(max = 10_000)
  public val content: String,
)
