package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for create operations - Comment made by a party involved in a service provider
 * product application.
 */
@Serializable
public data class ServiceProviderProductApplicationCommentCreateRequest(
  /**
   * Reference to the service provider product application.
   */
  @SerialName("service_provider_product_application_id")
  @get:NotNull
  public val serviceProviderProductApplicationId: Long,
  /**
   * The level of visibility of the comment.
   */
  @SerialName("visibility")
  @get:NotNull
  public val visibility: ServiceProviderProductApplicationCommentVisibility =
      ServiceProviderProductApplicationCommentVisibility.SAME_PARTY,
  /**
   * Free text content of the comment.
   */
  @SerialName("content")
  @get:NotNull
  @get:Size(max = 10_000)
  public val content: String,
)
