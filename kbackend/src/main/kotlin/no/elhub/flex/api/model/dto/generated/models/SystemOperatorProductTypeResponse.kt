package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Relation between a system operator and a product type they want to buy.
 */
@Serializable
public data class SystemOperatorProductTypeResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the system operator.
   */
  @SerialName("system_operator_id")
  @get:NotNull
  public val systemOperatorId: Long,
  /**
   * Reference to the product type.
   */
  @SerialName("product_type_id")
  @get:NotNull
  public val productTypeId: Long,
  /**
   * The status of the relation.
   */
  @SerialName("status")
  @get:NotNull
  public val status: SystemOperatorProductTypeStatus,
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
  @SerialName("system_operator")
  @get:Valid
  public val systemOperator: PartyResponse? = null,
  /**
   * Response schema - Product type.
   */
  @SerialName("product_type")
  @get:Valid
  public val productType: ProductTypeResponse? = null,
)
