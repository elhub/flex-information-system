package no.elhub.flex.jobs.eventworker.consumer

import arrow.core.Either
import arrow.core.raise.either
import com.zaxxer.hikari.HikariDataSource
import io.github.oshai.kotlinlogging.KotlinLogging
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.querySingle
import org.koin.core.annotation.Single
import java.sql.Connection
import java.sql.SQLException

/**
 * The positions of the event consumers, and the locks that make sure only one instance of each
 * consumer runs at a time. Consumers do not use this, the event worker does.
 */
interface EventConsumerRepository {
    /** Gives the consumer the position [startPosition] if it has none. */
    context(principal: FlexPrincipal)
    suspend fun register(name: String, startPosition: Long): Either<RepositoryError, Unit>

    /** Returns the ID of the last event the consumer has handled. */
    context(principal: FlexPrincipal)
    suspend fun getPosition(name: String): Either<RepositoryError, Long>

    /** Moves the position forward to [eventId]. The position never moves backwards. */
    context(principal: FlexPrincipal)
    suspend fun advance(name: String, eventId: Long): Either<RepositoryError, Unit>

    /**
     * Runs [block] while holding the lock of the consumer [name], and returns its result. Returns
     * `null` without running [block] if another instance holds the lock. The lock is released
     * when [block] ends, or if the process dies.
     *
     * The lock belongs to a database connection, and is lost if that connection dies. [block]
     * should call [ConsumerLock.ensureHeld] regularly to notice it.
     */
    suspend fun <T> withLock(name: String, block: suspend (lock: ConsumerLock) -> T): T?
}

/** A lock of a consumer that is held by the caller. */
interface ConsumerLock {
    /** @throws LockLostException if the lock is no longer held, so another instance can take it */
    fun ensureHeld()
}

class LockLostException(name: String) : IllegalStateException("The lock of the event consumer $name was lost")

private const val LOCK_CHECK_TIMEOUT_SECONDS = 5

private val logger = KotlinLogging.logger {}

@Single(createdAtStart = true)
class EventConsumerRepositoryImpl(private val dataSource: HikariDataSource) : EventConsumerRepository {

    context(principal: FlexPrincipal)
    override suspend fun register(name: String, startPosition: Long): Either<RepositoryError, Unit> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        """
                        INSERT INTO flex.event_consumer (name, last_event_id)
                        VALUES (:name, :start_position)
                        ON CONFLICT (name) DO NOTHING
                        """,
                        mapOf("name" to name, "start_position" to startPosition),
                    ).use { it.executeUpdate() }
                    Unit
                }.getOrElse { e ->
                    logger.error(e) { "register failed for consumer $name" }
                    raise(DatabaseError("Failed to register the event consumer $name"))
                }
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun getPosition(name: String): Either<RepositoryError, Long> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        "SELECT last_event_id FROM flex.event_consumer WHERE name = :name",
                        mapOf("name" to name),
                    ).querySingle { rs -> rs.getLong(1) }
                }.getOrElse { e ->
                    logger.error(e) { "getPosition failed for consumer $name" }
                    raise(DatabaseError("Failed to read the position of the event consumer $name"))
                } ?: raise(DatabaseError("The event consumer $name is not registered"))
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun advance(name: String, eventId: Long): Either<RepositoryError, Unit> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        """
                        UPDATE flex.event_consumer
                        SET last_event_id = :event_id, updated_at = now()
                        WHERE name = :name AND last_event_id < :event_id
                        """,
                        mapOf("name" to name, "event_id" to eventId),
                    ).use { it.executeUpdate() }
                    Unit
                }.getOrElse { e ->
                    logger.error(e) { "advance failed for consumer $name" }
                    raise(DatabaseError("Failed to move the position of the event consumer $name"))
                }
            }
        }

    override suspend fun <T> withLock(name: String, block: suspend (lock: ConsumerLock) -> T): T? {
        // a session level lock stays with the physical connection, so the connection is kept
        // for as long as the lock is held, and the lock is released before it goes back to the pool
        val conn = dataSource.connection
        var evict = false
        try {
            val acquired = try {
                tryLock(conn, name)
            } catch (e: SQLException) {
                evict = true
                throw e
            }
            if (!acquired) return null
            try {
                return block(HeldLock(conn, name))
            } finally {
                // if the lock cannot be released, the connection must not be reused
                evict = !runCatching { unlock(conn, name) }.getOrDefault(false)
            }
        } finally {
            if (evict) runCatching { dataSource.evictConnection(conn) }
            conn.close()
        }
    }

    /** The lock is held for as long as its connection lives, so checking the connection is enough. */
    private class HeldLock(private val conn: Connection, private val name: String) : ConsumerLock {
        override fun ensureHeld() {
            val alive = try {
                conn.isValid(LOCK_CHECK_TIMEOUT_SECONDS)
            } catch (e: SQLException) {
                false
            }
            if (!alive) throw LockLostException(name)
        }
    }

    private fun tryLock(conn: Connection, name: String): Boolean =
        conn.prepareStatement("SELECT pg_try_advisory_lock(hashtextextended(?, 0))").use { stmt ->
            stmt.setString(1, lockKey(name))
            stmt.executeQuery().use { rs -> rs.next() && rs.getBoolean(1) }
        }

    private fun unlock(conn: Connection, name: String): Boolean =
        conn.prepareStatement("SELECT pg_advisory_unlock(hashtextextended(?, 0))").use { stmt ->
            stmt.setString(1, lockKey(name))
            stmt.executeQuery().use { rs -> rs.next() && rs.getBoolean(1) }
        }

    private fun lockKey(name: String) = "event_consumer:$name"
}
