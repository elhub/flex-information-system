package no.elhub.flex.api.productapplication

import no.elhub.flex.api.model.dto.generated.models.SpgpaActivePower
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.FCR_DISTURBANCE
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.FCR_GROUP
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.FCR_NORMAL
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.MFRR
import no.elhub.flex.api.productapplication.ProductApplicationRegistry.MFRR_GROUP
import java.math.BigDecimal

private const val APPLICATION_DETAILS = "application_details"
private const val MAX_TEXT_LENGTH = 512
private const val MAX_POWER_SCALE = 3
private val MAX_POWER = BigDecimal("999999.999")

// The rules of the values in the details, which the structure of the OpenAPI document cannot express.

internal fun applicationValues(details: SpgpaApplicationDetails): List<String> = buildList {
    addAll(text("$APPLICATION_DETAILS.additional_information", details.additionalInformation))
    details.automaticFrequencyContainment?.let { fcr ->
        val path = "$APPLICATION_DETAILS.$FCR_GROUP"
        addAll(text("$path.service_provider_contact_information", fcr.serviceProviderContactInformation))
        addAll(text("$path.technical_contact_information", fcr.technicalContactInformation))
        addAll(power("$path.$FCR_NORMAL", fcr.automaticFrequencyContainmentNormal, equal = true))
        addAll(power("$path.$FCR_DISTURBANCE", fcr.automaticFrequencyContainmentDisturbance))
    }
    details.manualFrequencyRestoration?.manualFrequencyRestoration?.let { mfrr ->
        val path = "$APPLICATION_DETAILS.$MFRR_GROUP.$MFRR"
        addAll(power(path, SpgpaActivePower(mfrr.maximumActivePowerUp, mfrr.maximumActivePowerDown)))
        if (mfrr.rampingDescription.isBlank()) add("$path.ramping_description must not be empty")
    }
}

private fun text(path: String, value: String?): List<String> =
    if (value != null && value.length > MAX_TEXT_LENGTH) {
        listOf("$path must have at most $MAX_TEXT_LENGTH characters")
    } else {
        emptyList()
    }

/** The up and down power of a section, which are both required. FCR-N has the same power in both directions. */
internal fun power(path: String, power: SpgpaActivePower?, equal: Boolean = false): List<String> {
    if (power == null) return emptyList()
    return buildList {
        mapOf("maximum_active_power_up" to power.maximumActivePowerUp, "maximum_active_power_down" to power.maximumActivePowerDown)
            .forEach { (name, value) ->
                if (value < BigDecimal.ZERO || value > MAX_POWER || value.stripTrailingZeros().scale() > MAX_POWER_SCALE) {
                    add("$path.$name must be between 0 and $MAX_POWER, with at most $MAX_POWER_SCALE decimals")
                }
            }
        if (equal && power.maximumActivePowerUp.compareTo(power.maximumActivePowerDown) != 0) {
            add("$path.maximum_active_power_up and maximum_active_power_down must be equal")
        }
    }
}
