package no.elhub.flex.api.routes.serviceprovidinggroupproductapplication

import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.routing.method
import io.ktor.server.routing.route
import no.elhub.flex.api.routes.data.DATA_API_MOUNT_PATH
import no.elhub.flex.api.serviceprovidinggroupproductapplication.ServiceProvidingGroupProductApplicationHandler
import no.elhub.flex.auth.plugin.authenticatedRouting
import no.elhub.flex.auth.plugin.requireCallerScope
import no.elhub.flex.auth.plugin.requireScope
import no.elhub.flex.auth.scope.Scope
import no.elhub.flex.auth.scope.ScopeVerb

private const val RESOURCE = "service_providing_group_product_application"

/**
 * Registers the routes that write service providing group product applications. The scope for updating an
 * application depends on its ID, so it is checked in the route instead of with [requireScope].
 */
fun Application.serviceProvidingGroupProductApplicationRoutes() {
    val handler = ServiceProvidingGroupProductApplicationHandler()

    authenticatedRouting {
        route(DATA_API_MOUNT_PATH) {
            route("/$RESOURCE") {
                method(HttpMethod.Post) {
                    requireScope(Scope(ScopeVerb.Manage, "data:$RESOURCE"))
                    handle { handler.create(call) }
                }
            }
            route("/$RESOURCE/{id}") {
                method(HttpMethod.Patch) {
                    handle {
                        val id = call.parameters["id"]
                        if (id == null || call.requireCallerScope(Scope(ScopeVerb.Manage, "data:$RESOURCE:$id"))) handler.update(call)
                    }
                }
            }
        }
    }
}
