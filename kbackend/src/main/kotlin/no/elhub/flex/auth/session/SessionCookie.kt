package no.elhub.flex.auth.session

import io.ktor.http.Cookie
import io.ktor.server.application.ApplicationCall
import io.ktor.util.date.GMTDate

/** Name of the cookie carrying the opaque session token. */
const val SESSION_COOKIE_NAME = "__Host-flex_session"

/** The cookie carrying the session [token], which lives for [maxAgeSeconds]. */
fun sessionCookie(token: SessionToken, maxAgeSeconds: Int): Cookie =
    Cookie(
        name = SESSION_COOKIE_NAME,
        value = token.value,
        maxAge = maxAgeSeconds,
        path = "/",
        secure = true,
        httpOnly = true,
        extensions = mapOf("SameSite" to "Strict"),
    )

/** A cookie that makes the browser forget the session token. */
fun expiredSessionCookie(): Cookie =
    Cookie(
        name = SESSION_COOKIE_NAME,
        value = "not.a.session",
        maxAge = 0,
        expires = GMTDate.START,
        path = "/",
        secure = true,
        httpOnly = true,
        extensions = mapOf("SameSite" to "Strict"),
    )

/** Sets the session cookie, which carries the opaque session [token], on the response. */
fun ApplicationCall.setSessionCookie(token: SessionToken, maxAgeSeconds: Int) {
    response.cookies.append(sessionCookie(token, maxAgeSeconds))
}

/** Unsets the session cookie on the client. */
fun ApplicationCall.unsetSessionCookie() {
    response.cookies.append(expiredSessionCookie())
}

/** The session token of the request, or `null` if there is no session cookie or it is malformed. */
fun ApplicationCall.sessionToken(): SessionToken? =
    SessionToken.parse(request.cookies[SESSION_COOKIE_NAME])
