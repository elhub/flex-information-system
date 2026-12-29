package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for create operations - Relation between a system operator and a product type they
 * want to buy.
 */
@Serializable
public data class SystemOperatorProductTypeCreateRequest(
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
  public val status: SystemOperatorProductTypeStatus = SystemOperatorProductTypeStatus.ACTIVE,
)
