package no.elhub.flex.api.serviceprovidinggroupproductapplication

import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.HttpStatusCode
import no.elhub.flex.api.model.dto.generated.models.ErrorMessage
import no.elhub.flex.shared.tracing.TraceIdUtil.Companion.traceIdOrUnknown
import java.sql.SQLException

private val logger = KotlinLogging.logger {}

private const val CUSTOM_STATE_PREFIX = "PT"

/** A reason why a request is not served, with the status and the body to respond with. */
data class SpgpaFailure(val status: HttpStatusCode, val error: ErrorMessage) {
    companion object {
        fun badRequest(message: String) = SpgpaFailure(HttpStatusCode.BadRequest, ErrorMessage(code = "HTTP400", message = message))

        /** The error of the rejected request, with all the [problems] in the message. */
        fun badRequest(problems: List<String>) = badRequest(problems.joinToString("; "))

        /** The same answer as PostgREST gives when a single row is expected and row level security leaves none. */
        fun cannotUpdate() = SpgpaFailure(
            HttpStatusCode.NotAcceptable,
            ErrorMessage(code = "PGRST116", message = "User cannot update this resource"),
        )
    }
}

/**
 * The failure that a database error is reported as, following the conventions of PostgREST so that clients see the same
 * errors as before: a state `PT<status>` raised by a trigger gives that status, a lack of privileges gives 403,
 * a violated constraint gives 409 or 400.
 */
fun SQLException.toFailure(): SpgpaFailure {
    val state = sqlState.orEmpty()
    val text = message.orEmpty().lineSequence().firstOrNull().orEmpty().removePrefix("ERROR: ")
    val customStatus = state.removePrefix(CUSTOM_STATE_PREFIX).takeIf { state.startsWith(CUSTOM_STATE_PREFIX) }?.toIntOrNull()

    val status = when {
        customStatus != null -> HttpStatusCode.fromValue(customStatus)
        state == "42501" -> HttpStatusCode.Forbidden
        state == "23505" || state == "23503" -> HttpStatusCode.Conflict
        state.startsWith("23") || state.startsWith("22") || state == "P0001" -> HttpStatusCode.BadRequest
        else -> null
    }

    if (status == null) {
        logger.error(this) { "Unexpected database error while writing an application: $state $text" }
        return SpgpaFailure(
            HttpStatusCode.InternalServerError,
            ErrorMessage(
                code = "HTTP500",
                message = "An unexpected error occurred. If the issue persist, give this Trace ID to support: ${traceIdOrUnknown()}",
            ),
        )
    }

    val message = when {
        state == "42501" && text.startsWith("new row violates row-level security") -> "User cannot create this resource"
        else -> text
    }
    return SpgpaFailure(status, ErrorMessage(code = state, message = message))
}
