package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Service Providing Group Product Suspension Comment - history
 */
@Serializable
public data class ServiceProvidingGroupProductSuspensionCommentHistoryResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the service providing group product suspension.
   */
  @SerialName("service_providing_group_product_suspension_id")
  @get:NotNull
  public val serviceProvidingGroupProductSuspensionId: Long,
  /**
   * Reference to the identity that created the comment.
   */
  @SerialName("created_by")
  public val createdBy: Long? = null,
  /**
   * When the comment was added to the SPGPS.
   */
  @SerialName("created_at")
  public val createdAt: Instant? = null,
  /**
   * The level of visibility of the comment.
   */
  @SerialName("visibility")
  @get:NotNull
  public val visibility: ServiceProvidingGroupProductSuspensionCommentVisibility,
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
   * Reference to the resource that was updated.
   */
  @SerialName("service_providing_group_product_suspension_comment_id")
  @get:NotNull
  public val serviceProvidingGroupProductSuspensionCommentId: Long,
  /**
   * The identity that updated the resource when it was replaced.
   */
  @SerialName("replaced_by")
  public val replacedBy: Long? = null,
  /**
   * When the resource was replaced in the system.
   */
  @SerialName("replaced_at")
  public val replacedAt: Instant? = null,
  /**
   * Embedded service_providing_group_product_suspension_history
   */
  @SerialName("service_providing_group_product_suspension_history")
  @get:Valid
  public val serviceProvidingGroupProductSuspensionHistory:
      List<ServiceProvidingGroupProductSuspensionHistoryResponse>? = null,
)
