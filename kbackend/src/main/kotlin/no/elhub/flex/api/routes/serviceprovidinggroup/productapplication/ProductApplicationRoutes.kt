package no.elhub.flex.api.routes.serviceprovidinggroup.productapplication

import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.routing.method
import io.ktor.server.routing.route
import no.elhub.flex.api.routes.data.DATA_API_MOUNT_PATH
import no.elhub.flex.auth.plugin.FlexRole
import no.elhub.flex.auth.plugin.authenticatedRouting
import no.elhub.flex.auth.plugin.requireRoles
import no.elhub.flex.auth.plugin.requireScope
import no.elhub.flex.auth.scope.Scope
import no.elhub.flex.auth.scope.ScopeVerb
import org.koin.ktor.ext.inject

private const val SPGPA_RESOURCE = "service_providing_group_product_application"

private val SCOPE = Scope(ScopeVerb.Manage, "data:$SPGPA_RESOURCE")

/** Registers the routes that create and update service providing group product applications. */
fun Application.productApplicationRoutes() {
    authenticatedRouting {
        val handler: SpgpaWriteHandler by inject()
        route(DATA_API_MOUNT_PATH) {
            route("/$SPGPA_RESOURCE") {
                method(HttpMethod.Post) {
                    requireRoles(FlexRole.SERVICE_PROVIDER)
                    requireScope(SCOPE)
                    handle { handler.create(call) }
                }
            }
            route("/$SPGPA_RESOURCE/{id}") {
                method(HttpMethod.Patch) {
                    requireRoles(FlexRole.SERVICE_PROVIDER, FlexRole.FLEXIBILITY_INFORMATION_SYSTEM_OPERATOR, FlexRole.SYSTEM_OPERATOR)
                    requireScope(SCOPE)
                    handle { handler.update(call) }
                }
            }
        }
    }
}
