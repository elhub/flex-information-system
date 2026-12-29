package no.elhub.flex.api.validation

import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.left
import arrow.core.right
import jakarta.validation.Validation
import jakarta.validation.Validator
import kotlinx.serialization.KSerializer
import kotlinx.serialization.MissingFieldException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import no.elhub.flex.config.flexSerializersModule
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator

/** A request may have no other fields than the ones in the OpenAPI document. */
private val strictJson = Json {
    serializersModule = flexSerializersModule
    ignoreUnknownKeys = false
    explicitNulls = false
}

/** The messages only use the parameters of the constraints, so no Expression Language implementation is needed. */
private val validator: Validator = Validation.byDefaultProvider()
    .configure()
    .messageInterpolator(ParameterMessageInterpolator())
    .buildValidatorFactory()
    .validator

private val unknownKey = Regex("""Encountered an unknown key '([^']+)' at (?:offset \d+ at )?path: \$\.?(\S*)""")
private val upperCase = Regex("([A-Z])")

/**
 * Decodes a JSON element into a model generated from the OpenAPI document, giving the required fields,
 * the types, the enums and the unknown fields. Returns the problem found, or the model.
 */
fun <T : Any> decodeStrict(serializer: KSerializer<T>, element: JsonElement): Either<String, T> =
    try {
        strictJson.decodeFromJsonElement(serializer, element).right()
    } catch (e: MissingFieldException) {
        e.missingFields.joinToString(prefix = "Required field(s) missing: ").left()
    } catch (e: SerializationException) {
        decodingMessage(e).left()
    } catch (e: IllegalArgumentException) {
        // e.g. a number or a date that cannot be read
        decodingMessage(e).left()
    }

/**
 * Validates a request body against a model generated from the OpenAPI document:
 * - decoding it gives the required fields, the types, the enums and the unknown fields
 * - the Jakarta Validation annotations of the model give the constraints, e.g. lengths and ranges
 *
 * Returns the problems found, or none.
 */
fun <T : Any> validateRequest(serializer: KSerializer<T>, body: JsonObject): List<String> {
    val request = decodeStrict(serializer, body).getOrElse { return listOf(it) }

    return validator.validate(request)
        .map { "${snakeCase(it.propertyPath.toString())}: ${it.message}" }
        .sorted()
}

private fun decodingMessage(e: Exception): String {
    val text = e.message.orEmpty()
    unknownKey.find(text)?.let { match ->
        val path = match.groupValues[2].removeSuffix(".")
        return if (path.isEmpty()) "${match.groupValues[1]} is not a field of the resource" else "${match.groupValues[1]} is not a field of $path"
    }
    // only the first line, without the hints of kotlinx.serialization about its configuration
    return text.lineSequence().first().substringBefore(" Use '").trim().ifEmpty { "The request body is not valid" }
}

/** The path of the field in the request: the generated properties are the camel case versions of the field names. */
private fun snakeCase(propertyPath: String): String = propertyPath.replace(upperCase) { "_${it.value.lowercase()}" }
