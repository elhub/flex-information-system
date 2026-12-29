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
 * Technical Resource - history
 */
@Serializable
public data class TechnicalResourceHistoryResponse(
  /**
   * Unique surrogate identifier.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * Name of the technical resource. Maximum 128 characters.
   */
  @SerialName("name")
  @get:NotNull
  public val name: String,
  /**
   * Reference to the controllable unit that this technical resource belongs to.
   */
  @SerialName("controllable_unit_id")
  @get:NotNull
  public val controllableUnitId: Long,
  /**
   * Technologies of the technical resource. Multiple technologies can be given, e.g. solar and
   * battery for hybrid inverters.
   */
  @SerialName("technology")
  @get:NotNull
  @get:Size(min = 1)
  public val technology: List<Technology>,
  /**
   * Categories derived from the technologies of the technical resource. Automatically computed
   * based on the selected technologies.
   */
  @SerialName("category")
  public val category: List<Category>? = null,
  /**
   * Rated power in kilowatts. This is the maximum nominal continuous power of the device, typically
   * defined by the manufacturer.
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
   * Type of device for technical resources.
   */
  @SerialName("device_type")
  @get:NotNull
  public val deviceType: DeviceType,
  /**
   * The manufacturer of the device. Required if model or business id is provided.
   */
  @SerialName("make")
  @get:Size(max = 128)
  public val make: String? = null,
  /**
   * The model of the device.
   */
  @SerialName("model")
  @get:Size(max = 128)
  public val model: String? = null,
  /**
   * Business identifier of the device, such as a serial number or MAC address.
   */
  @SerialName("business_id")
  @get:Size(max = 256)
  public val businessId: String? = null,
  /**
   * The type of business identifier used for the device.
   */
  @SerialName("business_id_type")
  public val businessIdType: TechnicalResourceBusinessIdType? = null,
  /**
   * Free text field for extra information about the technical resource if needed.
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
   * Reference to the resource that was updated.
   */
  @SerialName("technical_resource_id")
  @get:NotNull
  public val technicalResourceId: Long,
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
   * Embedded controllable_unit_history
   */
  @SerialName("controllable_unit_history")
  @get:Valid
  public val controllableUnitHistory: List<ControllableUnitHistoryResponse>? = null,
)
