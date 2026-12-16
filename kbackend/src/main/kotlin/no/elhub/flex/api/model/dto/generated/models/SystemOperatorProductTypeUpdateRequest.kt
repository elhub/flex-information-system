package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for update operations - Relation between a system operator and a product type they
 * want to buy.
 */
@Serializable
public data class SystemOperatorProductTypeUpdateRequest(
  /**
   * The status of the relation.
   */
  @SerialName("status")
  @get:NotNull
  public val status: SystemOperatorProductTypeStatus = SystemOperatorProductTypeStatus.ACTIVE,
)
