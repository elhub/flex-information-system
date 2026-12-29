package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for controllable unit lookup operations
 */
@Serializable
public data class ControllableUnitLookupRequest(
  /**
   * Birth date (DDMMYY) of the end user if a person, or organisation number if an organisation.
   */
  @SerialName("end_user")
  @get:NotNull
  @get:Pattern(regexp = "^[0-9]{6}${'$'}|^[1-9][0-9]{8}${'$'}")
  public val endUser: String,
  /**
   * The business ID of the controllable unit to lookup.
   */
  @SerialName("controllable_unit")
  @get:Pattern(regexp =
      "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}${'$'}")
  public val controllableUnit: String? = null,
  /**
   * The accounting point ID of the controllable unit(s) to lookup. `GSRN` metering point id.
   */
  @SerialName("accounting_point")
  @get:Pattern(regexp = "^[1-9][0-9]{17}${'$'}")
  public val accountingPoint: String? = null,
)
