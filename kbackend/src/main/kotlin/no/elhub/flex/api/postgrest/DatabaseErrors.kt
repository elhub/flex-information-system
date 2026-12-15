package no.elhub.flex.api.postgrest

import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import no.elhub.flex.api.model.dto.generated.models.ErrorMessage
import org.postgresql.util.PSQLException
import java.sql.SQLException

private val customStatus = Regex("^PT([0-9]{3})$")

/**
 * The HTTP status of a database error, as PostgREST gives it, so that routes writing to the database
 * themselves answer like the routes served by PostgREST.
 * See https://docs.postgrest.org/en/stable/references/errors.html.
 */
@Suppress("CyclomaticComplexMethod")
fun databaseErrorStatus(sqlState: String): HttpStatusCode {
    customStatus.matchEntire(sqlState)?.let { return HttpStatusCode.fromValue(it.groupValues[1].toInt()) }
    return when {
        sqlState == "23503" || sqlState == "23505" -> HttpStatusCode.Conflict

        sqlState == "25006" -> HttpStatusCode.MethodNotAllowed

        sqlState == "42501" -> HttpStatusCode.Forbidden

        sqlState == "42883" || sqlState == "42P01" -> HttpStatusCode.NotFound

        sqlState == "P0001" -> HttpStatusCode.BadRequest

        sqlState.startsWith("08") || sqlState.startsWith("53") || sqlState.startsWith("54") -> HttpStatusCode.ServiceUnavailable

        sqlState.startsWith("0L") || sqlState.startsWith("0P") || sqlState.startsWith("28") -> HttpStatusCode.Forbidden

        listOf("09", "25", "2D", "38", "39", "3B", "40", "55", "57", "58", "F0", "HV", "P0", "XX").any { sqlState.startsWith(it) } ->
            HttpStatusCode.InternalServerError

        else -> HttpStatusCode.BadRequest
    }
}

/** The error message of a database error, as the PostgREST routes give it. */
fun databaseErrorMessage(method: HttpMethod, error: SQLException): ErrorMessage {
    val server = (error as? PSQLException)?.serverErrorMessage
    return ErrorMessage(
        code = error.sqlState ?: "HTTP500",
        message = friendlyMessage(method, server?.message ?: error.message.orEmpty()),
        details = server?.detail?.takeIf { it.isNotEmpty() },
        hint = server?.hint?.takeIf { it.isNotEmpty() },
    )
}
