package no.elhub.flex.api.serviceprovidinggroupproductapplication

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.json.Json
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetails
import no.elhub.flex.shared.db.createBigintArray
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.query
import no.elhub.flex.shared.db.querySingle
import java.sql.Connection

private val logger = KotlinLogging.logger {}

private const val VIEW = "api.service_providing_group_product_application"

/** A column to write, with the type to cast the value to in SQL. */
data class SpgpaColumn(val name: String, val value: Any?, val cast: String)

/** The stored state of an application that decides what a change of it means. */
data class CurrentApplication(
    val productTypeIds: List<Long>,
    val legacy: LegacyFields,
    val application: SpgpaApplicationDetails?,
    val assessment: SpgpaAssessmentDetails?,
)

/**
 * Database access of the applications for the endpoints that write them. The functions run on the connection of a
 * [no.elhub.flex.shared.db.FlexTransaction.flexTransaction], so the role of the caller and row level security apply.
 */
class ServiceProvidingGroupProductApplicationRepository(private val json: Json) {
    /**
     * The triggers on the tables refer to other tables without a schema, relying on the search path that PostgREST sets
     * (`api` for the views and `flex` as the extra search path), so the transaction needs the same.
     */
    fun useSearchPathOfPostgrest(conn: Connection) {
        conn.createStatement().use { it.execute("SET LOCAL search_path TO api, flex, public") }
    }

    /** The business IDs of the product types with the given IDs, which are missing for the IDs that do not exist. */
    fun businessIds(conn: Connection, ids: List<Long>): Map<Long, String> =
        conn.prepareNamed(
            "SELECT id, business_id FROM api.product_type WHERE id = ANY(:ids::bigint[])",
            mapOf("ids" to conn.createBigintArray(ids.distinct())),
        ).query { rs -> rs.getLong("id") to rs.getString("business_id") }.toMap()

    /** The application, locked for the update, or null if it does not exist or the caller cannot update it. */
    fun lockForUpdate(conn: Connection, id: Long): CurrentApplication? =
        conn.prepareNamed(
            """
            SELECT
                product_type_ids,
                maximum_active_power_up,
                maximum_active_power_down,
                ramping_capability,
                ramping_description,
                additional_information,
                application_details::text AS application_details,
                assessment_details::text AS assessment_details
            FROM $VIEW
            WHERE id = :id
            FOR UPDATE
            """,
            mapOf("id" to id),
        ).querySingle { rs ->
            @Suppress("UNCHECKED_CAST")
            CurrentApplication(
                productTypeIds = (rs.getArray("product_type_ids").array as Array<Long>).toList(),
                legacy = LegacyFields(
                    maximumActivePowerUp = rs.getBigDecimal("maximum_active_power_up"),
                    maximumActivePowerDown = rs.getBigDecimal("maximum_active_power_down"),
                    rampingCapability = rs.getString("ramping_capability"),
                    rampingDescription = rs.getString("ramping_description"),
                    additionalInformation = rs.getString("additional_information"),
                ),
                application = rs.getString("application_details")?.let { decode<SpgpaApplicationDetails>(it) },
                assessment = rs.getString("assessment_details")?.let { decode<SpgpaAssessmentDetails>(it) },
            )
        }

    fun insert(conn: Connection, columns: List<SpgpaColumn>): Long {
        val params = parameters(conn, columns)
        return conn.prepareNamed(
            """
            INSERT INTO $VIEW (${columns.joinToString { it.name }})
            VALUES (${columns.indices.joinToString { placeholder(it, columns[it]) }})
            RETURNING id
            """,
            params,
        ).querySingle { rs -> rs.getLong("id") } ?: error("Insert returned no row")
    }

    /** Whether an application was updated: it is not if row level security hides it from the caller. */
    fun update(conn: Connection, id: Long, columns: List<SpgpaColumn>): Boolean {
        val params = parameters(conn, columns) + ("id" to id)
        return conn.prepareNamed(
            """
            UPDATE $VIEW
            SET ${columns.indices.joinToString { "${columns[it].name} = ${placeholder(it, columns[it])}" }}
            WHERE id = :id
            RETURNING id
            """,
            params,
        ).querySingle { rs -> rs.getLong("id") } != null
    }

    /** The application as the API shows it, as JSON text. */
    fun representation(conn: Connection, id: Long): String? =
        conn.prepareNamed(
            "SELECT to_jsonb(application)::text AS application FROM $VIEW AS application WHERE id = :id",
            mapOf("id" to id),
        ).querySingle { rs -> rs.getString("application") }

    @Suppress("UNCHECKED_CAST")
    private fun parameters(conn: Connection, columns: List<SpgpaColumn>): Map<String, Any?> =
        columns.mapIndexed { index, column ->
            "c$index" to if (column.value is List<*>) conn.createBigintArray(column.value as List<Long>) else column.value
        }.toMap()

    private fun placeholder(index: Int, column: SpgpaColumn) = ":c$index::${column.cast}"

    private inline fun <reified T> decode(text: String): T? =
        runCatching { json.decodeFromString<T>(text) }
            .onFailure { logger.warn(it) { "Could not read the stored details of an application: ${it.message}" } }
            .getOrNull()
}
