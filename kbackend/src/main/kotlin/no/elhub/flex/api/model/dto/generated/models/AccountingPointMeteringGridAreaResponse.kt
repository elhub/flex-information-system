package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import kotlin.Long
import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response schema - Relation telling which metering grid area an accounting point belongs to.
 */
@Serializable
public data class AccountingPointMeteringGridAreaResponse(
  /**
   * The ID of the accounting point.
   */
  @SerialName("accounting_point_id")
  public val accountingPointId: Long? = null,
  /**
   * The metering grid area of the accounting point.
   */
  @SerialName("metering_grid_area_id")
  public val meteringGridAreaId: Long? = null,
  /**
   * The date from which the accounting point belongs to the metering grid area. Midnight aligned on
   * Norwegian timezone.
   */
  @SerialName("valid_from")
  public val validFrom: Instant? = null,
  /**
   * The date until which the accounting point belongs to the metering grid area. Midnight aligned
   * on Norwegian timezone.
   */
  @SerialName("valid_to")
  public val validTo: Instant? = null,
  /**
   * Response schema - Accounting point for a controllable unit.
   */
  @SerialName("accounting_point")
  @get:Valid
  public val accountingPoint: AccountingPointResponse? = null,
  /**
   * Response schema - Metering grid area to which accounting points belong.
   */
  @SerialName("metering_grid_area")
  @get:Valid
  public val meteringGridArea: MeteringGridAreaResponse? = null,
)
