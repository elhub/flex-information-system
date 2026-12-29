package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Relation between a service providing group and a system operator for a product
 * type, for the SPG to deliver a product to the SO later.
 */
@Serializable
public data class ServiceProvidingGroupProductApplicationResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Reference to the service providing group.
   */
  @SerialName("service_providing_group_id")
  @get:NotNull
  public val serviceProvidingGroupId: Long,
  /**
   * Reference to the procuring system operator.
   */
  @SerialName("procuring_system_operator_id")
  @get:NotNull
  public val procuringSystemOperatorId: Long,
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
  public val status: ServiceProvidingGroupProductApplicationStatus,
  /**
   * The maximum active power applied for in regulation direction up. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_up")
  @get:DecimalMin(
    value = "0",
    inclusive = true,
  )
  @get:DecimalMax(
    value = "999999.999",
    inclusive = true,
  )
  public val maximumActivePowerUp: BigDecimal? = null,
  /**
   * The maximum active power applied for in regulation direction down. Stored in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power_down")
  @get:DecimalMin(
    value = "0",
    inclusive = true,
  )
  @get:DecimalMax(
    value = "999999.999",
    inclusive = true,
  )
  public val maximumActivePowerDown: BigDecimal? = null,
  /**
   * Free text field for extra information about the application if needed (bidding periods,
   * unavailabilities, etc).
   */
  @SerialName("additional_information")
  @get:Size(max = 512)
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
   * Whether the service providing group can ramp in accordance with the product requirements during
   * both activation and deactivation.
   */
  @SerialName("ramping_capability")
  public val rampingCapability: ServiceProvidingGroupProductApplicationRampingCapability? = null,
  /**
   * Free text description of ramping details. Only required for product Manual Frequency
   * Restoration (mFRR).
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
   * When the prequalification expires.
   */
  @SerialName("prequalification_expires_at")
  public val prequalificationExpiresAt: Instant? = null,
  /**
   * What the service provider applies for, keyed by product group and then by product type. A group
   * is present if and only if one of its product types is applied for.
   */
  @SerialName("application_details")
  @get:Valid
  public val applicationDetails: SpgpaApplicationDetails? = null,
  /**
   * The response of the procuring system operator, keyed by product group and then by product type.
   */
  @SerialName("assessment_details")
  @get:Valid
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
   * Response schema - Group of controllable units
   */
  @SerialName("service_providing_group")
  @get:Valid
  public val serviceProvidingGroup: ServiceProvidingGroupResponse? = null,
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
  @SerialName("procuring_system_operator")
  @get:Valid
  public val procuringSystemOperator: PartyResponse? = null,
  /**
   * Embedded service_providing_group_product_application_attachment
   */
  @SerialName("attachment")
  @get:Valid
  public val attachment: List<ServiceProvidingGroupProductApplicationAttachmentResponse>? = null,
  /**
   * Embedded service_providing_group_product_application_comment
   */
  @SerialName("comment")
  @get:Valid
  public val comment: List<ServiceProvidingGroupProductApplicationCommentResponse>? = null,
)
