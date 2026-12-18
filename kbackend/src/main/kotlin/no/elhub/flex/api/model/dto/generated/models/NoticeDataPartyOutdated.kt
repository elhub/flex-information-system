package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Format of the data field in a notice with data.kind = notice.data.party.outdated
 */
@SerialName("notice.data.party.outdated")
@Serializable
public data class NoticeDataPartyOutdated(
  /**
   * Response schema - Entity - Natural or legal person
   *
   * An entity is a natural or legal person that can be a party in the Flexibility Information
   * System.
   *
   * Example entity types:
   *
   * * Person
   * * Organisation
   */
  @SerialName("entity")
  @get:Valid
  public val entity: EntityResponse? = null,
  /**
   * Response schema - The body that interacts with the Flexibility Information System
   *
   * A party is the thing that is authorized to access or modify data in the Flexiblity Information
   * System.
   *
   * Example party types:
   *
   * * Service Provider
   * * System Operator
   * * End User
   */
  @SerialName("party")
  @get:Valid
  public val party: PartyResponse? = null,
) : NoticeData
