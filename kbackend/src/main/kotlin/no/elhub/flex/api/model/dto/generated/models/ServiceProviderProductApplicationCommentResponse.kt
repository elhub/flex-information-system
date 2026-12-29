package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlin.Long
import kotlin.String
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Comment made by a party involved in a service provider product application.
 */
@Serializable
public data class ServiceProviderProductApplicationCommentResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the service provider product application.
   */
  @SerialName("service_provider_product_application_id")
  @get:NotNull
  public val serviceProviderProductApplicationId: Long,
  /**
   * Reference to the identity that created the comment.
   */
  @SerialName("created_by")
  public val createdBy: Long? = null,
  /**
   * When the comment was added to the SPPA.
   */
  @SerialName("created_at")
  public val createdAt: Instant? = null,
  /**
   * The level of visibility of the comment.
   */
  @SerialName("visibility")
  @get:NotNull
  public val visibility: ServiceProviderProductApplicationCommentVisibility,
  /**
   * Free text content of the comment.
   */
  @SerialName("content")
  @get:NotNull
  @get:Size(max = 10_000)
  public val content: String,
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
   * Response schema - Relation between a service provider and a system operator, for the SP to
   * apply for delivering the SO some of the types of product they want to buy on a flexibility market.
   */
  @SerialName("service_provider_product_application")
  @get:Valid
  public val serviceProviderProductApplication: ServiceProviderProductApplicationResponse? = null,
)
