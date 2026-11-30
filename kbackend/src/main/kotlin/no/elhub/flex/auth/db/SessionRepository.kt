package no.elhub.flex.auth.db

import arrow.core.Either
import arrow.core.raise.either
import io.github.oshai.kotlinlogging.KotlinLogging
import no.elhub.flex.auth.model.Session
import no.elhub.flex.auth.model.StoredTokenInfo
import no.elhub.flex.auth.session.SessionToken
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.NotFoundError
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.querySingle
import no.elhub.flex.shared.util.toKotlinInstant
import no.elhub.flex.shared.util.toSqlTimestamp
import org.koin.core.annotation.Single
import java.sql.ResultSet
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/** No session lasts longer than this. The time filter on `auth.token` relies on it. */
val MAX_SESSION_DURATION: Duration = 1.days

/** Access to the `auth.session` and `auth.token` tables. */
interface SessionRepository {

    /** Creates a session for [entityId] that expires at [expiresAt], and returns it as stored. */
    context(principal: FlexPrincipal)
    suspend fun insertSession(entityId: Long, expiresAt: Instant): Either<RepositoryError, Session>

    /** Inserts [token] in the session. */
    context(principal: FlexPrincipal)
    suspend fun insertToken(sessionId: UUID, token: SessionToken, expiresAt: Instant): Either<RepositoryError, Unit>

    /**
     * Finds information about the unexpired [token], whether it has been used or not.
     *
     * Returns [NotFoundError] when the token is unknown or expired.
     */
    context(principal: FlexPrincipal)
    suspend fun findToken(token: SessionToken): Either<RepositoryError, StoredTokenInfo>

    /**
     * Finds the session of the unexpired [token], whether it has been used or not.
     *
     * Returns [NotFoundError] when the token is unknown or expired.
     */
    context(principal: FlexPrincipal)
    suspend fun findSessionOfToken(token: SessionToken): Either<RepositoryError, Session>

    /**
     * Reads the session and locks its row until the end of the transaction, so that it cannot be deleted meanwhile.
     *
     * Returns [NotFoundError] when the session does not exist.
     */
    context(principal: FlexPrincipal)
    suspend fun lockSession(sessionId: UUID): Either<RepositoryError, Session>

    /**
     * Marks the unexpired and unused [token] as used. Returns `false` when there was no such token,
     * for instance because a concurrent call has just used it.
     */
    context(principal: FlexPrincipal)
    suspend fun claimToken(token: SessionToken): Either<RepositoryError, Boolean>

    /**
     * Deletes the session and, with it, all its tokens.
     *
     * Returns [NotFoundError] when the session does not exist.
     */
    context(principal: FlexPrincipal)
    suspend fun deleteSession(sessionId: UUID): Either<RepositoryError, Session>

    /**
     * Deletes the session of the unexpired [token], used or not, and with it all its tokens.
     *
     * Returns whether a session was deleted.
     */
    context(principal: FlexPrincipal)
    suspend fun deleteSessionOfToken(token: SessionToken): Either<RepositoryError, Boolean>
}

/** The statements of [SessionRepositoryImpl], to test that the ones on `auth.token` prune partitions. */
internal object SessionSql {
    /** The time filter on `auth.token`, which lets the database prune partitions. */
    private const val TOKEN_IN_TIME_RANGE = "t.expires_at > now() AND t.expires_at <= now() + interval '1 day'"

    const val FIND_TOKEN = """
        SELECT t.session_id, extract(epoch FROM now() - t.used_at) AS used_ago_seconds
        FROM auth.token AS t
        WHERE t.token_hash = :hash AND $TOKEN_IN_TIME_RANGE
    """

    const val FIND_SESSION_OF_TOKEN = """
        SELECT s.id, s.entity_id, s.expires_at
        FROM auth.token AS t
            INNER JOIN auth.session AS s ON s.id = t.session_id
        WHERE t.token_hash = :hash AND $TOKEN_IN_TIME_RANGE
    """

    const val CLAIM_TOKEN = """
        UPDATE auth.token AS t
        SET used_at = now()
        WHERE t.token_hash = :hash AND t.used_at IS NULL AND $TOKEN_IN_TIME_RANGE
    """

    const val DELETE_SESSION_OF_TOKEN = """
        DELETE FROM auth.session
        WHERE id = (SELECT t.session_id FROM auth.token AS t WHERE t.token_hash = :hash AND $TOKEN_IN_TIME_RANGE)
    """
}

private val logger = KotlinLogging.logger {}

@Single
class SessionRepositoryImpl : SessionRepository {

    context(principal: FlexPrincipal)
    override suspend fun insertSession(entityId: Long, expiresAt: Instant): Either<RepositoryError, Session> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        """
                        INSERT INTO auth.session (entity_id, expires_at) VALUES (:entity_id, :expires_at)
                        RETURNING id, entity_id, expires_at
                        """,
                        mapOf("entity_id" to entityId, "expires_at" to expiresAt.toSqlTimestamp()),
                    ).querySingle { it.toSession() }
                }.getOrElse { e ->
                    logger.error { "insertSession failed: ${e.message}" }
                    raise(DatabaseError("Failed to insert the session"))
                } ?: raise(DatabaseError("The session was not returned"))
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun insertToken(sessionId: UUID, token: SessionToken, expiresAt: Instant): Either<RepositoryError, Unit> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        "INSERT INTO auth.token (token_hash, session_id, expires_at) VALUES (:hash, :session_id, :expires_at)",
                        mapOf("hash" to token.hash(), "session_id" to sessionId, "expires_at" to expiresAt.toSqlTimestamp()),
                    ).use { it.executeUpdate() }
                }.getOrElse { e ->
                    logger.error { "insertToken failed: ${e.message}" }
                    raise(DatabaseError("Failed to insert the token"))
                }
                Unit
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun findToken(token: SessionToken): Either<RepositoryError, StoredTokenInfo> =
        flexTransaction { conn ->
            either {
                val row = runCatching {
                    conn.prepareNamed(SessionSql.FIND_TOKEN, mapOf("hash" to token.hash())).querySingle { rs ->
                        StoredTokenInfo(
                            sessionId = rs.getObject("session_id", UUID::class.java),
                            // null when the token has not been used
                            usedAgo = rs.getBigDecimal("used_ago_seconds")?.toDouble()?.seconds,
                        )
                    }
                }.getOrElse { e ->
                    logger.error { "findToken failed: ${e.message}" }
                    raise(DatabaseError("Failed to find the token"))
                }

                row ?: raise(NotFoundError("session token is unknown or expired"))
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun findSessionOfToken(token: SessionToken): Either<RepositoryError, Session> =
        flexTransaction { conn ->
            either {
                val row = runCatching {
                    conn.prepareNamed(SessionSql.FIND_SESSION_OF_TOKEN, mapOf("hash" to token.hash())).querySingle { it.toSession() }
                }.getOrElse { e ->
                    logger.error { "findSessionOfToken failed: ${e.message}" }
                    raise(DatabaseError("Failed to find the session"))
                }

                row ?: raise(NotFoundError("session token is unknown or expired"))
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun lockSession(sessionId: UUID): Either<RepositoryError, Session> =
        flexTransaction { conn ->
            either {
                // FOR KEY SHARE blocks anyone from updating or deleting the row
                // here we use it to prevent the session from being deleted by concurrent transactions
                val row = runCatching {
                    conn.prepareNamed(
                        "SELECT s.id, s.entity_id, s.expires_at FROM auth.session AS s WHERE s.id = :id FOR KEY SHARE",
                        mapOf("id" to sessionId),
                    ).querySingle { it.toSession() }
                }.getOrElse { e ->
                    logger.error { "lockSession failed: ${e.message}" }
                    raise(DatabaseError("Failed to lock the session"))
                }

                row ?: raise(NotFoundError("session does not exist"))
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun claimToken(token: SessionToken): Either<RepositoryError, Boolean> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(SessionSql.CLAIM_TOKEN, mapOf("hash" to token.hash())).use { it.executeUpdate() > 0 }
                }.getOrElse { e ->
                    logger.error { "claimToken failed: ${e.message}" }
                    raise(DatabaseError("Failed to claim the token"))
                }
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun deleteSession(sessionId: UUID): Either<RepositoryError, Session> =
        flexTransaction { conn ->
            either {
                val row = runCatching {
                    conn.prepareNamed(
                        "DELETE FROM auth.session WHERE id = :id RETURNING id, entity_id, expires_at",
                        mapOf("id" to sessionId),
                    ).querySingle { it.toSession() }
                }.getOrElse { e ->
                    logger.error { "deleteSession failed: ${e.message}" }
                    raise(DatabaseError("Failed to delete the session"))
                }

                row ?: raise(NotFoundError("session does not exist"))
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun deleteSessionOfToken(token: SessionToken): Either<RepositoryError, Boolean> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(SessionSql.DELETE_SESSION_OF_TOKEN, mapOf("hash" to token.hash())).use { it.executeUpdate() > 0 }
                }.getOrElse { e ->
                    logger.error { "deleteSessionOfToken failed: ${e.message}" }
                    raise(DatabaseError("Failed to delete the session of the token"))
                }
            }
        }
}

private fun ResultSet.toSession() =
    Session(
        id = getObject("id", UUID::class.java),
        entityId = getLong("entity_id"),
        expiresAt = getTimestamp("expires_at").toKotlinInstant(),
    )
