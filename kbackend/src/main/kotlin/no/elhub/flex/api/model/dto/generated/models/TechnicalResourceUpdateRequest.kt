package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import kotlin.String
import kotlin.collections.List
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for update operations - Technical unit being part of a controllable unit.
 */
@Serializable
public data class TechnicalResourceUpdateRequest(
  /**
   * Name of the technical resource. Maximum 128 characters.
   */
  @SerialName("name")
  public val name: String? = null,
  /**
   * Technologies of the technical resource. Multiple technologies can be given, e.g. solar and
   * battery for hybrid inverters.
   */
  @SerialName("technology")
  @get:Size(min = 1)
  public val technology: List<Technology>? = null,
  /**
   * Rated power in kilowatts. This is the maximum nominal continuous power of the device, typically
   * defined by the manufacturer.
   */
  @Contextual
  @SerialName("maximum_active_power")
  @get:DecimalMin(
    value = "0",
    inclusive = true,
  )
  @get:DecimalMax(
    value = "999999.999",
    inclusive = true,
  )
  public val maximumActivePower: BigDecimal? = null,
  /**
   * Type of device for technical resources.
   */
  @SerialName("device_type")
  public val deviceType: DeviceType? = null,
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
)
