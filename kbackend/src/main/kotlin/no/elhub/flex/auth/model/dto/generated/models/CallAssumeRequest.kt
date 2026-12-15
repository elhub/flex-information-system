package no.elhub.flex.auth.model.dto.generated.models

import kotlin.Int
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class CallAssumeRequest(
  /**
   * The party the user wants to assume.
   */
  @SerialName("party_id")
  public val partyId: Int,
)
