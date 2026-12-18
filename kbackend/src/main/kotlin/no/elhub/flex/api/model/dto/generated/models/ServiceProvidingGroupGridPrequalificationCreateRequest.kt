package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import kotlin.Long
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for create operations - Grid prequalification for service providing group
 */
@Serializable
public data class ServiceProvidingGroupGridPrequalificationCreateRequest(
  /**
   * Reference to the service providing group whose grid prequalification is tracked by the current
   * resource.
   */
  @SerialName("service_providing_group_id")
  @get:NotNull
  public val serviceProvidingGroupId: Long,
  /**
   * Reference to the `party` that is the impacted system operator.
   */
  @SerialName("impacted_system_operator_id")
  @get:NotNull
  public val impactedSystemOperatorId: Long,
  /**
   * The status of the grid prequalification for this service providing group.
   */
  @SerialName("status")
  @get:NotNull
  public val status: ServiceProvidingGroupGridPrequalificationStatus =
      ServiceProvidingGroupGridPrequalificationStatus.REQUESTED,
  /**
   * When the current grid prequalification was last approved.
   */
  @SerialName("prequalified_at")
  public val prequalifiedAt: Instant? = null,
)
