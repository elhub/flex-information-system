package no.elhub.flex.api.serviceprovidinggroup.productapplication.db

import arrow.core.Either
import arrow.core.raise.either
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import no.elhub.flex.api.serviceprovidinggroup.productapplication.ProductTypeRef
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.NotFoundError
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.ValidationError
import no.elhub.flex.shared.db.createBigintArray
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.query
import no.elhub.flex.shared.db.queryRequiredSingle
import no.elhub.flex.shared.db.querySingle
import org.koin.core.annotation.Single
import org.postgresql.util.PSQLException
import java.sql.Connection
import java.sql.SQLException

private const val VIEW = "api.service_providing_group_product_application"
private const val REQUEST_ERROR_SQL_STATE = "PT400"

/**
 * Repository for the writes of service providing group product applications, and the reads that go with them.
 *
 * All functions receive the caller's [FlexPrincipal] via context parameter so the row level security applies.
 */
interface SpgpaWriteRepository {

    /** The application, locked until the end of the transaction, or [NotFoundError] if the caller cannot update it. */
    context(principal: FlexPrincipal)
    suspend fun getForUpdate(id: Long): Either<RepositoryError, JsonObject>

    /** The product types with the given [ids], without those that do not exist. */
    context(principal: FlexPrincipal)
    suspend fun getProductTypes(ids: List<Long>): Either<RepositoryError, List<ProductTypeRef>>

    /** Creates an application with the fields of the [body], and returns it. */
    context(principal: FlexPrincipal)
    suspend fun insert(body: JsonObject): Either<RepositoryError, JsonObject>

    /** Updates the fields of the [body] of the application, and returns it, or [NotFoundError] if the caller cannot update it. */
    context(principal: FlexPrincipal)
    suspend fun update(id: Long, body: JsonObject): Either<RepositoryError, JsonObject>
}

private val logger = KotlinLogging.logger {}

@Single(createdAtStart = true)
class SpgpaWriteRepositoryImpl : SpgpaWriteRepository {

    context(principal: FlexPrincipal)
    override suspend fun getForUpdate(id: Long): Either<RepositoryError, JsonObject> =
        flexTransaction { conn -> find(conn, id, lock = true) }

    context(principal: FlexPrincipal)
    override suspend fun getProductTypes(ids: List<Long>): Either<RepositoryError, List<ProductTypeRef>> =
        flexTransaction { conn ->
            Either.catch {
                conn.prepareNamed(
                    "SELECT id, business_id, product_group FROM api.product_type WHERE id = ANY(:ids)",
                    mapOf("ids" to conn.createBigintArray(ids)),
                ).query { ProductTypeRef(it.getLong("id"), it.getString("business_id"), it.getString("product_group")) }
            }.toRepositoryResult()
        }

    // The columns are the fields of the request, which have been checked against the OpenAPI document,
    // and the values are converted to the types of the columns by the database.
    context(principal: FlexPrincipal)
    override suspend fun insert(body: JsonObject): Either<RepositoryError, JsonObject> =
        flexTransaction { conn ->
            either {
                val columns = body.keys.joinToString()
                val id = Either.catch {
                    useTriggerSchemas(conn)
                    conn.prepareNamed(
                        """
                        INSERT INTO $VIEW ($columns)
                        SELECT $columns FROM json_populate_record(NULL::$VIEW, :body::json)
                        RETURNING id
                        """,
                        mapOf("body" to body.toString()),
                    ).queryRequiredSingle { it.getLong("id") }
                }.toRepositoryResult().bind()
                find(conn, id).bind()
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun update(id: Long, body: JsonObject): Either<RepositoryError, JsonObject> =
        flexTransaction { conn ->
            either {
                if (body.isNotEmpty()) {
                    val columns = body.keys.joinToString()
                    Either.catch {
                        useTriggerSchemas(conn)
                        conn.prepareNamed(
                            """
                            UPDATE $VIEW SET ($columns) = (SELECT $columns FROM json_populate_record(NULL::$VIEW, :body::json))
                            WHERE id = :id
                            RETURNING id
                            """,
                            mapOf("body" to body.toString(), "id" to id),
                        ).querySingle { it.getLong("id") }
                    }.toRepositoryResult().bind() ?: raise(NotFoundError("Application not found: id=$id"))
                }
                find(conn, id).bind()
            }
        }

    private fun find(conn: Connection, id: Long, lock: Boolean = false): Either<RepositoryError, JsonObject> =
        either {
            Either.catch {
                conn.prepareNamed(
                    "SELECT to_jsonb(a)::text AS application FROM $VIEW AS a WHERE id = :id${if (lock) " FOR UPDATE" else ""}",
                    mapOf("id" to id),
                ).querySingle { Json.parseToJsonElement(it.getString("application")) as JsonObject }
            }.toRepositoryResult().bind() ?: raise(NotFoundError("Application not found: id=$id"))
        }

    // the triggers of the tables refer to other tables without their schema
    private fun useTriggerSchemas(conn: Connection) {
        conn.createStatement().use { it.execute("SET LOCAL search_path TO api, flex, public") }
    }

    private fun <T> Either<Throwable, T>.toRepositoryResult(): Either<RepositoryError, T> =
        mapLeft { e ->
            val sqlException = generateSequence(e) { it.cause }.filterIsInstance<SQLException>().firstOrNull()
            if (sqlException?.sqlState == REQUEST_ERROR_SQL_STATE) {
                // raised by the rules of the database, and meant for the caller
                ValidationError((sqlException as? PSQLException)?.serverErrorMessage?.message ?: sqlException.message.orEmpty())
            } else {
                logger.error { "Query on $VIEW failed: ${e.message}" }
                DatabaseError("Query on $VIEW failed")
            }
        }
}
