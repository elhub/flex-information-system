package no.elhub.flex.api.productapplication

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import no.elhub.flex.shared.db.createBigintArray
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.query
import no.elhub.flex.shared.db.querySingle
import java.sql.Connection

private const val VIEW = "api.$SPGPA_RESOURCE"

/** The queries of [SpgpaWriteHandler], run in its transaction with the rights of the caller. */
internal object SpgpaWriteRepository {
    /** The application, if the caller can update it. The row is locked until the end of the transaction. */
    fun currentApplication(conn: Connection, id: Long): JsonObject? =
        conn.prepareNamed(
            "SELECT to_jsonb(a)::text AS application FROM $VIEW AS a WHERE id = :id FOR UPDATE",
            mapOf("id" to id),
        ).querySingle { Json.parseToJsonElement(it.getString("application")) as JsonObject }

    fun application(conn: Connection, id: Long): String? =
        conn.prepareNamed(
            "SELECT to_jsonb(a)::text AS application FROM $VIEW AS a WHERE id = :id",
            mapOf("id" to id),
        ).querySingle { it.getString("application") }

    fun productTypes(conn: Connection, ids: List<Long>): List<ProductTypeRef> =
        conn.prepareNamed(
            "SELECT id, business_id, product_group FROM api.product_type WHERE id = ANY(:ids)",
            mapOf("ids" to conn.createBigintArray(ids)),
        ).query { ProductTypeRef(it.getLong("id"), it.getString("business_id"), it.getString("product_group")) }

    // The columns are the fields of the request, which the OpenAPI document has checked, and the values are
    // converted to the types of the columns by the database, like PostgREST does.
    fun insert(conn: Connection, body: JsonObject): Long {
        val columns = body.keys.joinToString()
        return conn.prepareNamed(
            """
            INSERT INTO $VIEW ($columns)
            SELECT $columns FROM json_populate_record(NULL::$VIEW, :body::json)
            RETURNING id
            """,
            mapOf("body" to Json.encodeToString(JsonObject.serializer(), body)),
        ).querySingle { it.getLong("id") }!!
    }

    fun update(conn: Connection, id: Long, body: JsonObject): Long? {
        if (body.isEmpty()) return id
        val columns = body.keys.joinToString()
        return conn.prepareNamed(
            """
            UPDATE $VIEW SET ($columns) = (SELECT $columns FROM json_populate_record(NULL::$VIEW, :body::json))
            WHERE id = :id
            RETURNING id
            """,
            mapOf("body" to Json.encodeToString(JsonObject.serializer(), body), "id" to id),
        ).querySingle { it.getLong("id") }
    }
}
