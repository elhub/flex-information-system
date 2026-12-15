package no.elhub.flex.api.openapi

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.networknt.schema.Schema
import com.networknt.schema.SchemaLocation
import com.networknt.schema.SchemaRegistry
import com.networknt.schema.dialect.Dialects
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import java.util.concurrent.ConcurrentHashMap

private const val DOCUMENT_IRI = "https://flex.internal/openapi/data/openapi.json"
private const val DOCUMENT_RESOURCE = "/openapi/data/openapi.json"

/** Numbers are read as decimals, so that `multipleOf` is checked exactly. */
private val mapper = ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)

/**
 * Validates request bodies against the schemas of the data API's OpenAPI document, which is the reference for
 * the fields, types and constraints of the API.
 */
class OpenApiValidator(document: JsonObject) {
    private val schemas = document["components"]?.jsonObject?.get("schemas")?.jsonObject ?: JsonObject(emptyMap())

    private val registry = SchemaRegistry.withDialect(Dialects.getOpenApi31()) { builder ->
        builder.resourceLoaders { loaders ->
            loaders.resources(mapOf(DOCUMENT_IRI to Json.encodeToString(JsonElement.serializer(), withNullable(document))))
        }
    }

    private val compiled = ConcurrentHashMap<String, Schema>()

    /** The messages of everything in [body] that does not match the schema [schemaName], with no unknown fields. */
    fun validate(schemaName: String, body: JsonObject): List<String> {
        val properties = schemas[schemaName]?.jsonObject?.get("properties")?.jsonObject?.keys
            ?: error("unknown schema $schemaName")
        val unknown = body.keys.filter { it !in properties }.map { "$it is not a field of the resource" }

        val schema = compiled.getOrPut(schemaName) {
            registry.getSchema(SchemaLocation.of("$DOCUMENT_IRI#/components/schemas/$schemaName"))
        }
        val errors = schema.validate(mapper.readTree(Json.encodeToString(JsonObject.serializer(), body)))
            .filterNot { it.isNoise() }
            .map { error ->
                val path = error.instanceLocation.toString().trim('/', '$').replace('/', '.')
                if (path.isEmpty()) error.message else "$path: ${error.message}"
            }
        return unknown + errors
    }

    /**
     * A nullable field is `anyOf` its schema or `null`: when the value is invalid, the errors of its schema are the
     * relevant ones, and the errors saying that it is not `null`, or not valid against any of the two, add nothing.
     */
    private fun com.networknt.schema.Error.isNoise(): Boolean =
        keyword == "anyOf" || (keyword == "type" && schemaNode.let { it?.asText() == "null" || it?.get("type")?.asText() == "null" })

    companion object {
        /** The validator of the data API's OpenAPI document, as packaged with the application. */
        val data: OpenApiValidator by lazy {
            val text = OpenApiValidator::class.java.getResource(DOCUMENT_RESOURCE)?.readText()
                ?: error("$DOCUMENT_RESOURCE is missing")
            OpenApiValidator(Json.parseToJsonElement(text).jsonObject)
        }

        /**
         * The document still marks nullable fields with the OpenAPI 3.0 keyword `nullable`, which JSON Schema
         * does not know: they become schemas that accept `null`.
         */
        internal fun withNullable(element: JsonElement): JsonElement = when (element) {
            is JsonObject -> {
                var converted = element.filterKeys { it != "nullable" }.mapValues { (_, value) -> withNullable(value) }
                // a reference that may be null: the referenced schema may accept null itself, so not oneOf
                if (isOneOfWithNull(converted)) converted = converted - "oneOf" + ("anyOf" to converted.getValue("oneOf"))
                if (element["nullable"] == JsonPrimitive(true)) converted = acceptNull(converted)
                JsonObject(converted)
            }

            is JsonArray -> JsonArray(element.map(::withNullable))

            else -> element
        }

        private fun isOneOfWithNull(schema: Map<String, JsonElement>): Boolean =
            (schema["oneOf"] as? JsonArray)?.any { it == JsonObject(mapOf("type" to JsonPrimitive("null"))) } == true

        private fun acceptNull(schema: Map<String, JsonElement>): Map<String, JsonElement> {
            val nullType = JsonPrimitive("null")
            val result = schema.toMutableMap()
            when (val type = schema["type"]) {
                is JsonPrimitive -> result["type"] = JsonArray(listOf(type, nullType))
                is JsonArray -> if (nullType !in type) result["type"] = JsonArray(type + nullType)
                else -> {}
            }
            (schema["enum"] as? JsonArray)?.let { if (JsonNull !in it) result["enum"] = JsonArray(it + JsonNull) }
            return result
        }
    }
}
