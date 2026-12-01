package no.elhub.flex.api.model.dto.generated.models

import java.math.BigDecimal
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Service Providing Group Product Application - history
 */
@Serializable
public data class ServiceProvidingGroupProductApplicationHistoryResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the service providing group.
   */
  @SerialName("service_providing_group_id")
  public val serviceProvidingGroupId: Long,
  /**
   * Reference to the procuring system operator.
   */
  @SerialName("procuring_system_operator_id")
  public val procuringSystemOperatorId: Long,
  /**
   * References to the product types.
   */
  @SerialName("product_type_ids")
  public val productTypeIds: List<Long>,
  /**
   * The status of the application.
   */
  @SerialName("status")
  public val status: ServiceProvidingGroupProductApplicationStatus,
  /**
   * Deprecated, use `application_details`. The maximum active power applied for in regulation
   * direction up. Stored in kilowatts. Only used for mFRR and for product types without
   * product-specific details, and kept in sync with `application_details`.
   */
  @Contextual
  @SerialName("maximum_active_power_up")
  public val maximumActivePowerUp: BigDecimal? = null,
  /**
   * Deprecated, use `application_details`. The maximum active power applied for in regulation
   * direction down. Stored in kilowatts. Only used for mFRR and for product types without
   * product-specific details, and kept in sync with `application_details`.
   */
  @Contextual
  @SerialName("maximum_active_power_down")
  public val maximumActivePowerDown: BigDecimal? = null,
  /**
   * Deprecated, use `application_details`. Free text field for extra information about the
   * application if needed (bidding periods, unavailabilities, etc).
   */
  @SerialName("additional_information")
  public val additionalInformation: String? = null,
  /**
   * When the product application was last prequalified.
   */
  @SerialName("prequalified_at")
  public val prequalifiedAt: Instant? = null,
  /**
   * When the product application was last verified.
   */
  @SerialName("verified_at")
  public val verifiedAt: Instant? = null,
  /**
   * Deprecated, use `application_details`. Whether the service providing group can ramp in
   * accordance with the product requirements during both activation and deactivation.
   */
  @SerialName("ramping_capability")
  public val rampingCapability: ServiceProvidingGroupProductApplicationRampingCapability? = null,
  /**
   * Deprecated, use `application_details`. Free text description of ramping details. Only required
   * for product Manual Frequency Restoration (mFRR).
   */
  @SerialName("ramping_description")
  public val rampingDescription: String? = null,
  /**
   * When the application was first created.
   */
  @SerialName("created_at")
  public val createdAt: Instant? = null,
  /**
   * When the application was last marked complete by the procuring system operator.
   */
  @SerialName("complete_at")
  public val completeAt: Instant? = null,
  /**
   * When the product application was put to requested.
   */
  @SerialName("requested_at")
  public val requestedAt: Instant? = null,
  /**
   * Product-specific input from the applicant (service provider). The variant is identified by
   * `kind` and depends on the product types of the application.
   */
  @SerialName("application_details")
  public val applicationDetails: SpgpaApplicationDetails? = null,
  /**
   * Product-specific response from the procuring system operator. The variant is identified by
   * `kind`, which is the same as the `kind` of the application details. Only FCR has an assessment for
   * now.
   */
  @SerialName("assessment_details")
  public val assessmentDetails: SpgpaAssessmentDetails? = null,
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
  @SerialName("service_providing_group_product_application_id")
  public val serviceProvidingGroupProductApplicationId: Long,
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
   * Embedded service_providing_group_history
   */
  @SerialName("service_providing_group_history")
  public val serviceProvidingGroupHistory: List<ServiceProvidingGroupHistoryResponse>? = null,
  /**
   * Embedded party_history
   */
  @SerialName("procuring_system_operator_history")
  public val procuringSystemOperatorHistory: List<PartyHistoryResponse>? = null,
  /**
   * Embedded service_providing_group_product_application_attachment_history
   */
  @SerialName("attachment_history")
  public val attachmentHistory:
      List<ServiceProvidingGroupProductApplicationAttachmentHistoryResponse>? = null,
  /**
   * Embedded service_providing_group_product_application_comment_history
   */
  @SerialName("comment_history")
  public val commentHistory: List<ServiceProvidingGroupProductApplicationCommentHistoryResponse>? =
      null,
)
