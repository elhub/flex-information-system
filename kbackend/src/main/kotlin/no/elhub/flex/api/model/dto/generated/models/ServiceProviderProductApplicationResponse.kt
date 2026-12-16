package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Relation between a service provider and a system operator, for the SP to apply
 * for delivering the SO some of the types of product they want to buy on a flexibility market.
 */
@Serializable
public data class ServiceProviderProductApplicationResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the service provider.
   */
  @SerialName("service_provider_id")
  @get:NotNull
  public val serviceProviderId: Long,
  /**
   * Reference to the system operator.
   */
  @SerialName("system_operator_id")
  @get:NotNull
  public val systemOperatorId: Long,
  /**
   * References to the product types.
   */
  @SerialName("product_type_ids")
  @get:NotNull
  public val productTypeIds: List<Long>,
  /**
   * The status of the application.
   */
  @SerialName("status")
  @get:NotNull
  public val status: ServiceProviderProductApplicationStatus,
  /**
   * When the product application was last validated.
   */
  @SerialName("qualified_at")
  public val qualifiedAt: Instant? = null,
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
   * Response schema - The body that interacts with the Flexibility Information System
   *
   * A party is the thing that is authorized to access or modify data in the Flexiblity Information
   * System.
   *
   * Example party types:
   *
   * * Service Provider
   * * System Operator
   * * End User
   */
  @SerialName("service_provider")
  @get:Valid
  public val serviceProvider: PartyResponse? = null,
  /**
   * Response schema - The body that interacts with the Flexibility Information System
   *
   * A party is the thing that is authorized to access or modify data in the Flexiblity Information
   * System.
   *
   * Example party types:
   *
   * * Service Provider
   * * System Operator
   * * End User
   */
  @SerialName("system_operator")
  @get:Valid
  public val systemOperator: PartyResponse? = null,
  /**
   * Embedded service_provider_product_application_comment
   */
  @SerialName("comment")
  @get:Valid
  public val comment: List<ServiceProviderProductApplicationCommentResponse>? = null,
)
