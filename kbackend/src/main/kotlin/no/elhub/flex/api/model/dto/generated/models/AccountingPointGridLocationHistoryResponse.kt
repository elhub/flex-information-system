package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import kotlin.Long
import kotlin.String
import kotlin.time.Instant
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Accounting Point Grid Location - history
 */
@Serializable
public data class AccountingPointGridLocationHistoryResponse(
  /**
   * Unique surrogate key.
   */
  @SerialName("id")
  public val id: Long? = null,
  /**
   * The accounting point this grid location belongs to.
   */
  @SerialName("accounting_point_id")
  @get:NotNull
  public val accountingPointId: Long,
  /**
   * The type of object in the common grid model that the accounting point is at.
   */
  @SerialName("object_type")
  @get:NotNull
  public val objectType: AccountingPointGridLocationObjectType,
  /**
   * Business identifier (mRID) referencing the object in the common grid model (NEMO).
   */
  @SerialName("business_id")
  @get:NotNull
  @get:Pattern(regexp =
      "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}${'$'}")
  public val businessId: String,
  /**
   * Name of the grid model object at the location.
   */
  @SerialName("name")
  @get:NotNull
  @get:Size(max = 512)
  public val name: String,
  /**
   * Nominal voltage level at the grid location, in kilovolt (kV).
   */
  @Contextual
  @SerialName("nominal_voltage")
  @get:NotNull
  @get:DecimalMin(
    value = "0",
    inclusive = true,
  )
  @get:DecimalMax(
    value = "999999.999",
    inclusive = true,
  )
  public val nominalVoltage: BigDecimal,
  /**
   * Free text field for extra information about the grid location if needed.
   */
  @SerialName("additional_information")
  public val additionalInformation: String? = null,
  /**
   * How the grid location was determined. When a system operator creates or updates a grid
   * location, this field is set automatically: `cso` if the SO is the connecting system operator, `so`
   * otherwise.
   */
  @SerialName("source")
  public val source: AccountingPointGridLocationSource? = null,
  /**
   * Indicates how the grid location was determined. Guessed means that Flexibility Information
   * System has estimated the location, while confirmed means that someone has verified it.
   */
  @SerialName("quality")
  @get:NotNull
  public val quality: AccountingPointGridLocationQuality,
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
  @SerialName("accounting_point_grid_location_id")
  @get:NotNull
  public val accountingPointGridLocationId: Long,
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
)
