package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for create operations - The relation allowing a procuring system operator to
 * temporarily suspend a service provider from delivering them products of the given types.
 */
@Serializable
public data class ServiceProviderProductSuspensionCreateRequest(
  /**
   * Reference to the procuring system operator suspending the service provider.
   */
  @SerialName("procuring_system_operator_id")
  public val procuringSystemOperatorId: Long? = null,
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
)
