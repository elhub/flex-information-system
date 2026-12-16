package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for update operations - Group of controllable units
 */
@Serializable
public data class ServiceProvidingGroupUpdateRequest(
  /**
   * Free text name of the service providing group.
   */
  @SerialName("name")
  @get:Size(max = 128)
  public val name: String? = null,
  /**
   * The bidding zone that restricts which CUs that can be added to the group. Also known as
   * scheduling area or price area for TSO.
   */
  @SerialName("bidding_zone")
  public val biddingZone: ServiceProvidingGroupBiddingZone? = null,
  /**
   * The status of the group.
   */
  @SerialName("status")
  @get:NotNull
  public val status: ServiceProvidingGroupStatus = ServiceProvidingGroupStatus.NEW,
  /**
   * Free text field for extra information about the service providing group if needed.
   */
  @SerialName("additional_information")
  public val additionalInformation: String? = null,
  /**
   * The business identifier of the service providing group. Format depends on `business_id_type`.
   */
  @SerialName("business_id")
  public val businessId: String? = null,
  /**
   * The type of the business identifier.
   */
  @SerialName("business_id_type")
  public val businessIdType: ServiceProvidingGroupBusinessIdType? = null,
)
