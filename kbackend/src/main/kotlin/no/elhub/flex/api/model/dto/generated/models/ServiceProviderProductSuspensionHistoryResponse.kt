package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Service Provider Product Suspension - history
 */
@Serializable
public data class ServiceProviderProductSuspensionHistoryResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the procuring system operator suspending the service provider.
   */
  @SerialName("procuring_system_operator_id")
  @get:NotNull
  public val procuringSystemOperatorId: Long,
  /**
   * Reference to the service provider being suspended.
   */
  @SerialName("service_provider_id")
  @get:NotNull
  public val serviceProviderId: Long,
  /**
   * References to the suspended product types.
   */
  @SerialName("product_type_ids")
  @get:NotNull
  public val productTypeIds: List<Long>,
  /**
   * The reason for the suspension.
   */
  @SerialName("reason")
  @get:NotNull
  public val reason: ServiceProviderProductSuspensionReason,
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
  @SerialName("service_provider_product_suspension_id")
  @get:NotNull
  public val serviceProviderProductSuspensionId: Long,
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
   * Embedded party_history
   */
  @SerialName("procuring_system_operator_history")
  @get:Valid
  public val procuringSystemOperatorHistory: List<PartyHistoryResponse>? = null,
  /**
   * Embedded party_history
   */
  @SerialName("service_provider_history")
  @get:Valid
  public val serviceProviderHistory: List<PartyHistoryResponse>? = null,
  /**
   * Embedded service_provider_product_suspension_comment_history
   */
  @SerialName("comment_history")
  @get:Valid
  public val commentHistory: List<ServiceProviderProductSuspensionCommentHistoryResponse>? = null,
)
