package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import kotlin.Long
import kotlin.String
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The accounting point behind which the controllable units are located.
 */
@Serializable
public data class ControllableUnitLookupResponseAccountingPoint(
  /**
   * The surrogate key of the accounting point.
   */
  @SerialName("id")
  @get:NotNull
  public val id: Long,
  /**
   * The GSRN metering point ID of the accounting point.
   */
  @SerialName("business_id")
  @get:NotNull
  @get:Pattern(regexp = "^[1-9][0-9]{17}${'$'}")
  public val businessId: String,
)
