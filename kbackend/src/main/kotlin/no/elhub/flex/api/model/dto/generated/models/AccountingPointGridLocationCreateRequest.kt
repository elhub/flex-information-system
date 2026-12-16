package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import kotlin.Long
import kotlin.String
import kotlinx.serialization.Contextual
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for create operations - The electrical (topological) location of an accounting
 * point in the common grid model (Nemo).
 */
@Serializable
public data class AccountingPointGridLocationCreateRequest(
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
   * Indicates how the grid location was determined. Guessed means that Flexibility Information
   * System has estimated the location, while confirmed means that someone has verified it.
   */
  @SerialName("quality")
  @get:NotNull
  public val quality: AccountingPointGridLocationQuality,
)
