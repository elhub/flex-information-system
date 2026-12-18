package no.elhub.flex.api.routes.productapplication

import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.routing.method
import io.ktor.server.routing.route
import no.elhub.flex.api.productapplication.SPGPA_RESOURCE
import no.elhub.flex.api.productapplication.SpgpaWriteHandler
import no.elhub.flex.api.routes.data.DATA_API_MOUNT_PATH
import no.elhub.flex.auth.plugin.authenticatedRouting

/** Registers the routes that create and update service providing group product applications. */
fun Application.productApplicationRoutes() {
    authenticatedRouting {
        val handler = SpgpaWriteHandler()
        route(DATA_API_MOUNT_PATH) {
            route("/$SPGPA_RESOURCE") {
                method(HttpMethod.Post) { handle { handler.create(call) } }
            }
            route("/$SPGPA_RESOURCE/{id}") {
                method(HttpMethod.Patch) { handle { handler.update(call) } }
            }
        }
    }
}
