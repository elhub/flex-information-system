package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import kotlin.collections.List
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Format of the data field in a notice with data.kind = notice.data.valid_time.outside_contract
 */
@SerialName("notice.data.valid_time.outside_contract")
@Serializable
public data class NoticeDataValidTimeOutsideContract(
  /**
   * Partial timeline data that is relevant to mention, in a notice for instance. Multirange format,
   * i.e., array of start/end timestamp pairs.
   */
  @SerialName("invalid_timeline")
  @get:Valid
  public val invalidTimeline: List<TimelineMultiRange>? = null,
) : NoticeData
