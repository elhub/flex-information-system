package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import kotlin.Boolean
import kotlin.Long
import kotlin.String
import kotlin.collections.List
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Controllable unit
 */
@Serializable
public data class ControllableUnitResponse(
  /**
   * Unique surrogate key.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Unique business identifier for the controllable unit.
   */
  @SerialName("business_id")
  @get:Pattern(regexp =
      "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}${'$'}")
  public val businessId: String? = null,
  /**
   * Free text name of the controllable unit.
   */
  @SerialName("name")
  @get:NotNull
  @get:Size(max = 512)
  public val name: String,
  /**
   * The usage date when the controllable unit is first active.
   */
  @SerialName("start_date")
  public val startDate: LocalDate? = null,
  /**
   * The status of the controllable unit.
   */
  @SerialName("status")
  @get:NotNull
  public val status: ControllableUnitStatus,
  /**
   * The regulation direction of the controllable unit. `up` means it can be used to increase
   * production or decrease consumption, while `down` means to decrease production or increase
   * consumption.
   */
  @SerialName("regulation_direction")
  @get:NotNull
  public val regulationDirection: ControllableUnitRegulationDirection,
  /**
   * Maximum continuous active power (flexible power) that the controllable unit can produce or
   * consume, i.e. deliver for balancing and congestion services, in kilowatts.
   */
  @Contextual
  @SerialName("maximum_active_power")
  @get:NotNull
  @get:DecimalMin(
    value = "0",
    inclusive = true,
  )
  @get:DecimalMax(
    value = "999999.999",
    inclusive = true,
  )
  public val maximumActivePower: BigDecimal,
  /**
   * Whether the controllable unit is small or not, following NCDR. Current threshold for this to be
   * true is <= 50 kW of flexible power.
   */
  @SerialName("is_small")
  public val isSmall: Boolean? = null,
  /**
   * Reference to the accounting point that the controllable unit is connected to.
   */
  @SerialName("accounting_point_id")
  @get:NotNull
  public val accountingPointId: Long,
  /**
   * Free text field for extra information about the controllable unit if needed.
   */
  @SerialName("additional_information")
  public val additionalInformation: String? = null,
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
   * Response schema - Accounting point for a controllable unit.
   */
  @SerialName("accounting_point")
  @get:Valid
  public val accountingPoint: AccountingPointResponse? = null,
  /**
   * Embedded controllable_unit_suspension
   */
  @SerialName("suspension")
  @get:Valid
  public val suspension: List<ControllableUnitSuspensionResponse>? = null,
  /**
   * Embedded controllable_unit_service_provider
   */
  @SerialName("service_provider")
  @get:Valid
  public val serviceProvider: List<ControllableUnitServiceProviderResponse>? = null,
  /**
   * Response schema - Aggregated summary of technical resources belonging to a controllable unit.
   */
  @SerialName("summary")
  @get:Valid
  public val summary: ControllableUnitSummaryResponse? = null,
  /**
   * Embedded service_providing_group_membership
   */
  @SerialName("service_providing_group_membership")
  @get:Valid
  public val serviceProvidingGroupMembership: List<ServiceProvidingGroupMembershipResponse>? = null,
  /**
   * Embedded technical_resource
   */
  @SerialName("technical_resource")
  @get:Valid
  public val technicalResource: List<TechnicalResourceResponse>? = null,
)
