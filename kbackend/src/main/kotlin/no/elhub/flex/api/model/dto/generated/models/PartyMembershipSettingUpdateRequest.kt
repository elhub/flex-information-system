package no.elhub.flex.api.model.dto.generated.models

import kotlin.Boolean
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request schema for update operations - Personal settings of an entity for its membership of a
 * party.
 * One record exists per party membership and is created together with it.
 */
@Serializable
public data class PartyMembershipSettingUpdateRequest(
  /**
   * Whether the entity wants to receive email notifications on behalf of the party.
   */
  @SerialName("email_notifications_enabled")
  public val emailNotificationsEnabled: Boolean = true,
)
