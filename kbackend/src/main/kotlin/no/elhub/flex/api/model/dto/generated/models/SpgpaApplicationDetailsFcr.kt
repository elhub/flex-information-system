package no.elhub.flex.api.model.dto.generated.models

import kotlin.Boolean
import kotlin.String
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Application details for Frequency Containment Reserve (FCR), with `kind` =
 * automatic_frequency_containment. It covers FCR-N (product type automatic_frequency_containment),
 * FCR-D (product type automatic_frequency_containment_disturbance) or both. The sections `fcr_n` and
 * `fcr_d` are present if and only if the respective product type is in `product_type_ids`. Answered by
 * `spgpa_assessment_details_fcr`.
 */
@SerialName("automatic_frequency_containment")
@Serializable
public data class SpgpaApplicationDetailsFcr(
  /**
   * Contact information of the person at the service provider.
   */
  @SerialName("service_provider_contact_information")
  public val serviceProviderContactInformation: String,
  /**
   * Contact information of the technical contact person.
   */
  @SerialName("technical_contact_information")
  public val technicalContactInformation: String,
  /**
   * Whether the service providing group has a limited energy reservoir.
   */
  @SerialName("limited_energy_reservoir")
  public val limitedEnergyReservoir: Boolean,
  /**
   * Whether the service providing group has variable production or consumption.
   */
  @SerialName("variable_production_consumption")
  public val variableProductionConsumption: Boolean,
  /**
   * The date the prequalification test is planned for.
   */
  @SerialName("planned_prequalification_test_date")
  public val plannedPrequalificationTestDate: LocalDate,
  /**
   * The section of FCR-N in the FCR application details. It is required if and only if the product
   * type automatic_frequency_containment (FCR-N) is in `product_type_ids`. FCR-N is symmetric, so both
   * directions are required and must be equal.
   */
  @SerialName("fcr_n")
  public val fcrN: SpgpaApplicationDetailsFcrN? = null,
  /**
   * The section of FCR-D in the FCR application details. It is required if and only if the product
   * type automatic_frequency_containment_disturbance (FCR-D) is in `product_type_ids`. At least one of
   * the directions is required.
   */
  @SerialName("fcr_d")
  public val fcrD: SpgpaApplicationDetailsFcrD? = null,
) : SpgpaApplicationDetails
