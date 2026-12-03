package no.elhub.flex.shared.auth

/**
 * Represents the database identity used to enforce row-level security on every transaction.
 *
 * Derived from an access token for real user requests, or constructed directly for
 * system/internal operations.
 *
 * @property role the Postgres role name — used in `SET LOCAL ROLE`
 * @property eid the external identity provider ID — `"0"` for system roles
 */
data class FlexPrincipal(
    val role: String,
    val eid: String,
) {
    companion object {
        /** The principal of callers without identity, e.g. during login. It has no eid, so no entity settings are applied. */
        val anonymous = FlexPrincipal(role = "flex_anonymous", eid = "")

        /** A system principal for the notification pipeline, using role `flex_internal_event_notification` and eid `"0"`. */
        val internalEventNotification = FlexPrincipal(role = "flex_internal_event_notification", eid = "0")

        /**
         * A system principal for the session and token tables of the auth API, using role
         * `flex_internal_auth` and eid `"0"`.
         */
        val internalAuth = FlexPrincipal(role = "flex_internal_auth", eid = "0")

        /** A system principal that bypasses RLS by using role `flex_internal_data` and eid `"0"`. */
        val internalData = FlexPrincipal(role = "flex_internal_data", eid = "0")

        /** A system principal allowed to run the `staging.*` functions and write to the staging tables. */
        val staging = FlexPrincipal(role = "flex_staging_structure_data", eid = "0")
    }
}
