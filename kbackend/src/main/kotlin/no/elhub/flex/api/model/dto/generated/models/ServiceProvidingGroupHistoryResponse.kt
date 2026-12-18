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
 * Service providing group - history
 */
@Serializable
public data class ServiceProvidingGroupHistoryResponse(
  /**
   * Unique surrogate key.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Free text name of the service providing group.
   */
  @SerialName("name")
  @get:NotNull
  @get:Size(max = 128)
  public val name: String,
  /**
   * Reference to the `party` (service provider) managing the group.
   */
  @SerialName("service_provider_id")
  @get:NotNull
  public val serviceProviderId: Long,
  /**
   * The bidding zone that restricts which CUs that can be added to the group. Also known as
   * scheduling area or price area for TSO.
   */
  @SerialName("bidding_zone")
  @get:NotNull
  public val biddingZone: ServiceProvidingGroupBiddingZone,
  /**
   * The status of the group.
   */
  @SerialName("status")
  @get:NotNull
  public val status: ServiceProvidingGroupStatus,
  /**
   * Free text field for extra information about the service providing group if needed.
   */
  @SerialName("additional_information")
  public val additionalInformation: String? = null,
  /**
   * When the service providing group was first created.
   */
  @SerialName("created_at")
  public val createdAt: Instant? = null,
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
  @SerialName("service_providing_group_id")
  @get:NotNull
  public val serviceProvidingGroupId: Long,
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
  @SerialName("service_provider_history")
  @get:Valid
  public val serviceProviderHistory: List<PartyHistoryResponse>? = null,
  /**
   * Embedded service_providing_group_membership_history
   */
  @SerialName("membership_history")
  @get:Valid
  public val membershipHistory: List<ServiceProvidingGroupMembershipHistoryResponse>? = null,
  /**
   * Embedded service_providing_group_grid_prequalification_history
   */
  @SerialName("grid_prequalification_history")
  @get:Valid
  public val gridPrequalificationHistory:
      List<ServiceProvidingGroupGridPrequalificationHistoryResponse>? = null,
  /**
   * Embedded service_providing_group_grid_suspension_history
   */
  @SerialName("grid_suspension_history")
  @get:Valid
  public val gridSuspensionHistory: List<ServiceProvidingGroupGridSuspensionHistoryResponse>? =
      null,
  /**
   * Embedded service_providing_group_product_application_history
   */
  @SerialName("product_application_history")
  @get:Valid
  public val productApplicationHistory:
      List<ServiceProvidingGroupProductApplicationHistoryResponse>? = null,
  /**
   * Embedded service_providing_group_product_suspension_history
   */
  @SerialName("product_suspension_history")
  @get:Valid
  public val productSuspensionHistory: List<ServiceProvidingGroupProductSuspensionHistoryResponse>?
      = null,
)
