package no.elhub.flex.api.model.dto.generated.models

import kotlin.Boolean
import kotlin.String
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Application details of the group Automatic Frequency Containment. The sections are present if and
 * only if the matching product type is applied for.
 */
@Serializable
public data class SpgpaApplicationDetailsFcr(
  @SerialName("service_provider_contact_information")
  public val serviceProviderContactInformation: String,
  @SerialName("technical_contact_information")
  public val technicalContactInformation: String,
  @SerialName("limited_energy_reservoir")
  public val limitedEnergyReservoir: Boolean,
  @SerialName("variable_production_consumption")
  public val variableProductionConsumption: Boolean,
  @SerialName("planned_prequalification_test_date")
  public val plannedPrequalificationTestDate: LocalDate,
  /**
   * Maximum active power in both regulation directions, in kilowatts. Both directions are required,
   * use 0 for a direction that is not offered.
   */
  @SerialName("automatic_frequency_containment_normal")
  public val automaticFrequencyContainmentNormal: SpgpaActivePower? = null,
  /**
   * Maximum active power in both regulation directions, in kilowatts. Both directions are required,
   * use 0 for a direction that is not offered.
   */
  @SerialName("automatic_frequency_containment_disturbance")
  public val automaticFrequencyContainmentDisturbance: SpgpaActivePower? = null,
)
