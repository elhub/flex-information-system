package no.elhub.flex.config

import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.KotlinxSerializationConverter
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import no.elhub.flex.api.util.BigDecimalSerializer
import java.math.BigDecimal

/** Serializers for the types that the generated DTOs mark as `@Contextual`. */
val flexSerializersModule = SerializersModule {
    contextual(BigDecimal::class, BigDecimalSerializer)
}

fun Application.configureSerialization() {
    val defaultJson =
        Json {
            serializersModule = flexSerializersModule
            encodeDefaults = true
            explicitNulls = false
            isLenient = true
            allowSpecialFloatingPointValues = true
            allowStructuredMapKeys = true
            prettyPrint = false
            useArrayPolymorphism = true
            ignoreUnknownKeys = true
        }
    install(ContentNegotiation) {
        json(json = defaultJson)
        // React-Admin PostgREST library asks for this special content type on
        // PATCH requests. By default Ktor does not know how to handle it and
        // would return a 406 Not Acceptable error instead. This line makes sure
        // any API errors on PATCH requests are properly sent and not hidden by
        // a HTTP 406 instead.
        register(ContentType("application", "vnd.pgrst.object+json"), KotlinxSerializationConverter(defaultJson))
    }
}
