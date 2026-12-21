package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for create operations - Comment made by a party involved in a service providing
 * group product suspension.
 */
@Serializable
public data class ServiceProvidingGroupProductSuspensionCommentCreateRequest(
  /**
   * Reference to the service providing group product suspension.
   */
  @SerialName("service_providing_group_product_suspension_id")
  @get:NotNull
  public val serviceProvidingGroupProductSuspensionId: Long,
  /**
   * The level of visibility of the comment.
   */
  @SerialName("visibility")
  @get:NotNull
  public val visibility: ServiceProvidingGroupProductSuspensionCommentVisibility =
      ServiceProvidingGroupProductSuspensionCommentVisibility.SAME_PARTY,
  /**
   * Free text content of the comment.
   */
  @SerialName("content")
  @get:NotNull
  @get:Size(max = 10_000)
  public val content: String,
)
