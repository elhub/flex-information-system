package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.String
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - File attachment associated with a service providing group product application,
 * allowing involved parties to exchange supporting documents.
 */
@Serializable
public data class ServiceProvidingGroupProductApplicationAttachmentResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the service providing group product application.
   */
  @SerialName("service_providing_group_product_application_id")
  @get:NotNull
  public val serviceProvidingGroupProductApplicationId: Long,
  /**
   * Identifier of the object to which the attachment is linked.
   */
  @SerialName("object_id")
  @get:NotNull
  public val objectId: String,
  /**
   * Original filename of the attachment.
   */
  @SerialName("filename")
  @get:NotNull
  public val filename: String,
  /**
   * Sanitised filename safe for storage.
   */
  @SerialName("filename_sanitised")
  @get:NotNull
  public val filenameSanitised: String,
  /**
   * MIME type of the attachment.
   */
  @SerialName("content_type")
  @get:NotNull
  public val contentType: ServiceProvidingGroupProductApplicationAttachmentContentType,
  /**
   * Size of the attachment in bytes.
   */
  @SerialName("size_bytes")
  @get:NotNull
  public val sizeBytes: Long,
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
   * Response schema - Relation between a service providing group and a system operator for a
   * product type, for the SPG to deliver a product to the SO later.
   */
  @SerialName("service_providing_group_product_application")
  @get:Valid
  public val serviceProvidingGroupProductApplication:
      ServiceProvidingGroupProductApplicationResponse? = null,
)
