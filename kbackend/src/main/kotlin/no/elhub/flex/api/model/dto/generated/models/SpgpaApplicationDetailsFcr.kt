package no.elhub.flex.api.model.dto.generated.models

import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import kotlin.Boolean
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Application details of the group Automatic Frequency Containment. The sections are present if and
 * only if the matching product type is applied for.
 */
@Serializable
public data class SpgpaApplicationDetailsFcr(
  /**
   * Contact details of a person. At least one of the fields must be given.
   */
  @SerialName("service_provider_contact_information")
  @get:NotNull
  @get:Valid
  public val serviceProviderContactInformation: ContactInformation,
  /**
   * Contact details of a technical contact person. All of the fields are required.
   */
  @SerialName("technical_contact_information")
  @get:NotNull
  @get:Valid
  public val technicalContactInformation: TechnicalContactInformation,
  @SerialName("limited_energy_reservoir")
  @get:NotNull
  public val limitedEnergyReservoir: Boolean,
  @SerialName("variable_production_consumption")
  @get:NotNull
  public val variableProductionConsumption: Boolean,
  @SerialName("planned_prequalification_test_date")
  @get:NotNull
  public val plannedPrequalificationTestDate: LocalDate,
  /**
   * Maximum active power in both regulation directions, in kilowatts.
   */
  @SerialName("automatic_frequency_containment_normal")
  @get:Valid
  public val automaticFrequencyContainmentNormal: SpgpaActivePower? = null,
  /**
   * Maximum active power in both regulation directions, in kilowatts.
   */
  @SerialName("automatic_frequency_containment_disturbance")
  @get:Valid
  public val automaticFrequencyContainmentDisturbance: SpgpaActivePower? = null,
)
