package no.elhub.flex.jobs.syncgridmodel

import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.jobs.JobError
import no.elhub.flex.shared.adapter.AdapterClientConfig
import no.elhub.flex.shared.adapter.AdapterHttpClient
import no.elhub.flex.shared.adapter.AdapterWireMockServer
import no.elhub.flex.shared.db.FlexTransaction
import java.sql.ResultSet

private const val API_KEY = "secret-key"

private const val KRUS = "b1000001-0000-4000-8000-000000000001"
private const val KOPP = "fa000002-0000-4000-8000-000000000002"
private const val GLASS = "a5000003-0000-4000-8000-000000000003"
private const val SOL = "b1000001-0000-4000-8000-000000000012"

private const val LINE1 = "11100001-0000-4000-8000-000000000001"
private const val LINE2 = "11100001-0000-4000-8000-000000000002"
private const val BOBLELAND = "ae000001-0000-4000-8000-000000000001"
private const val FRUKTLAND = "ae000002-0000-4000-8000-000000000002"

private data class Row(val businessId: String, val name: String, val status: String)

/**
 * Runs the whole sync job against the real database: the adapter is a WireMock stub and the
 * database is the Testcontainers Postgres, connected as `flex_staging_structure_data`.
 *
 * The stubbed adapter returns the grid model test data package (db/test_data/staging).
 */
class SyncGridModelDataJobTest : FunSpec({
    extensions(AdapterWireMockServer)

    fun job(finalise: Boolean = true) = SyncGridModelDataJob(
        adapterClient = AdapterHttpClient(AdapterClientConfig(AdapterWireMockServer.baseUrl(), API_KEY)),
        gridModelRepository = GridModelRepositoryImpl(),
        config = SyncGridModelDataConfig(finalise),
    )

    fun stubAdapter(body: String) = AdapterWireMockServer.stubFor(
        get(urlPathEqualTo("/grid_model"))
            .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json").withBody(body)),
    )

    fun stubScenario() = AdapterWireMockServer.stubFor(
        get(urlPathEqualTo("/grid_model"))
            .willReturn(
                aResponse().withStatus(200).withHeader("Content-Type", "application/json")
                    .withBodyFile("grid-model-200.json"),
            ),
    )

    // The scenario package with its areas and area members replaced
    fun stubScenarioWith(areas: List<JsonElement>? = null, areaMembers: List<JsonElement>? = null) {
        val scenario = Json.parseToJsonElement(scenarioJson()).jsonObject
        stubAdapter(
            JsonObject(
                scenario + buildMap {
                    areas?.let { put("areas", JsonArray(it)) }
                    areaMembers?.let { put("area_members", JsonArray(it)) }
                },
            ).toString(),
        )
    }

    fun stubScenarioWithout(vararg fields: String) {
        val scenario = Json.parseToJsonElement(scenarioJson()).jsonObject
        stubAdapter(JsonObject(scenario + fields.associateWith { JsonNull }).toString())
    }

    beforeSpec { FlexTransaction.init(PostgresTestContainer.stagingDatabase) }
    afterSpec { FlexTransaction.init(PostgresTestContainer.database) }

    beforeTest {
        AdapterWireMockServer.resetAll()
        PostgresTestContainer.withConnection { conn ->
            conn.createStatement().use {
                it.execute("TRUNCATE flex.area_member, flex.area, flex.line, flex.substation, flex.substation_cluster CASCADE")
            }
        }
    }

    test("sync loads substation clusters, substations and lines into flex") {
        stubScenario()

        job().run().shouldBeRight()

        clusters() shouldBe listOf(
            Row(GLASS, "Glass", "active"),
            Row(KRUS, "Krus", "active"),
            Row(KOPP, "Kopp", "active"),
        )
        substations().size shouldBe 7
        substations().all { it.status == "active" } shouldBe true
        lines() shouldBe listOf(
            Row("11100001-0000-4000-8000-000000000001", "Linje1", "active"),
            Row("11100001-0000-4000-8000-000000000002", "Linje2", "active"),
        )
        areas() shouldBe listOf(BOBLELAND to "Bobleland", FRUKTLAND to "Fruktland")
        areaMembers() shouldBe scenarioMembers

        query(
            """
            SELECT s.kind, s.primary_concessionaire, s.voltage_levels::text, sc.business_id,
                   ST_Y(s.position), ST_X(s.position)
            FROM flex.substation AS s
                INNER JOIN flex.substation_cluster AS sc ON sc.id = s.substation_cluster_id
            WHERE s.business_id = '$SOL'
            """.trimIndent(),
        ) {
            listOf(it.getString(1), it.getString(2), it.getString(3), it.getString(4), it.getDouble(5), it.getDouble(6))
        }.single() shouldBe listOf("transformer", "BKK", "{11.000,66.000}", KRUS, 60.3975, 5.3269)

        query(
            """
            SELECT f.business_id, t.business_id
            FROM flex.line AS l
                INNER JOIN flex.substation_cluster AS f ON f.id = l.from_substation_cluster_id
                INNER JOIN flex.substation_cluster AS t ON t.id = l.to_substation_cluster_id
            ORDER BY l.business_id
            """.trimIndent(),
        ) { it.getString(1) to it.getString(2) } shouldBe listOf(KRUS to KOPP, KRUS to GLASS)
    }

    test("running the sync twice gives the same result as running it once") {
        stubScenario()
        job().run().shouldBeRight()
        val clusters = clusters()
        val substations = substations()
        val lines = lines()
        val areas = areas()
        val areaMembers = areaMembers()
        val recordTimes = recordTimes()

        job().run().shouldBeRight()

        clusters() shouldBe clusters
        substations() shouldBe substations
        lines() shouldBe lines
        areas() shouldBe areas
        areaMembers() shouldBe areaMembers
        // no-op merge: nothing is detected as changed, so no new versions are recorded
        recordTimes() shouldBe recordTimes
    }

    test("without finalise, data is only loaded into staging") {
        stubScenario()

        job(finalise = false).run().shouldBeRight()

        query("SELECT count(*) FROM staging.substation_cluster") { it.getInt(1) } shouldBe listOf(3)
        query("SELECT count(*) FROM staging.substation") { it.getInt(1) } shouldBe listOf(7)
        query("SELECT count(*) FROM staging.line") { it.getInt(1) } shouldBe listOf(2)
        query("SELECT count(*) FROM staging.area") { it.getInt(1) } shouldBe listOf(2)
        query("SELECT count(*) FROM staging.area_member") { it.getInt(1) } shouldBe listOf(4)
        clusters() shouldBe emptyList()
        substations() shouldBe emptyList()
        lines() shouldBe emptyList()
        areas() shouldBe emptyList()
        areaMembers() shouldBe emptyList()
    }

    test("an adapter response that would remove too much data is rejected and flex is left untouched") {
        stubScenario()
        job().run().shouldBeRight()
        val substations = substations()

        stubAdapter("""{"substations": [], "substation_clusters": [], "lines": [], "areas": [], "area_members": []}""")
        job().run().shouldBeLeft().shouldBeInstanceOf<JobError.DatabaseError>()

        substations() shouldBe substations
        query("SELECT count(*) FROM staging.substation") { it.getInt(1) } shouldBe listOf(7)
    }

    test("an area is renamed in place, keeping its id") {
        stubScenario()
        job().run().shouldBeRight()
        val id = query("SELECT id FROM flex.area WHERE business_id = '$BOBLELAND'") { it.getLong(1) }

        stubScenarioWith(areas = listOf(area(BOBLELAND, "Bobleland EDIT"), area(FRUKTLAND, "Fruktland")))
        job().run().shouldBeRight()

        areas() shouldBe listOf(BOBLELAND to "Bobleland EDIT", FRUKTLAND to "Fruktland")
        query("SELECT id FROM flex.area WHERE business_id = '$BOBLELAND'") { it.getLong(1) } shouldBe id
        areaMembers() shouldBe scenarioMembers
    }

    test("a new area with members is added") {
        stubScenario()
        job().run().shouldBeRight()
        val newArea = "ae000003-0000-4000-8000-000000000003"

        stubScenarioWith(
            areas = scenarioAreas + area(newArea, "Nyland"),
            areaMembers = scenarioMemberJson + member(newArea, KOPP, LINE1),
        )
        job().run().shouldBeRight()

        areas().map { it.second } shouldBe listOf("Bobleland", "Fruktland", "Nyland")
        areaMembers() shouldBe (scenarioMembers + Member(newArea, KOPP, LINE1)).sorted()
    }

    // Enough rows so that removing one stays above the 80% safety threshold
    fun largerModel(): Pair<List<JsonElement>, List<JsonElement>> {
        val extraAreas = (4..6).map { area("ae00000$it-0000-4000-8000-00000000000$it", "Extra$it") }
        val extraMembers = extraAreas.map { member(it.jsonObject["mrid"]!!.jsonPrimitive.content, KOPP, null) }
        return (scenarioAreas + extraAreas) to (scenarioMemberJson + extraMembers)
    }

    test("an area missing from the source is deleted together with its members") {
        val (allAreas, allMembers) = largerModel()
        stubScenarioWith(areas = allAreas, areaMembers = allMembers)
        job().run().shouldBeRight()
        val removed = allAreas.last().jsonObject["mrid"]!!.jsonPrimitive.content

        stubScenarioWith(
            areas = allAreas.dropLast(1),
            areaMembers = allMembers.filterNot { it.jsonObject["area_mrid"]!!.jsonPrimitive.content == removed },
        )
        job().run().shouldBeRight()

        areas().size shouldBe allAreas.size - 1
        areas().none { it.first == removed } shouldBe true
        areaMembers().size shouldBe allMembers.size - 1
        areaMembers().none { it.area == removed } shouldBe true
    }

    test("members of an area missing from the source are dropped even if the source still lists them") {
        val (allAreas, allMembers) = largerModel()
        stubScenarioWith(areas = allAreas, areaMembers = allMembers)
        job().run().shouldBeRight()

        // the member is silently ignored by the view, so it is deleted along with the area
        stubScenarioWith(areas = allAreas.dropLast(1), areaMembers = allMembers)
        job().run().shouldBeRight()

        areas().size shouldBe allAreas.size - 1
        areaMembers().size shouldBe allMembers.size - 1
    }

    test("a member missing from the source is deleted") {
        val (allAreas, allMembers) = largerModel()
        stubScenarioWith(areas = allAreas, areaMembers = allMembers)
        job().run().shouldBeRight()

        stubScenarioWith(areas = allAreas, areaMembers = allMembers.filterNot { it.jsonObject["line_mrid"] != null })
        job().run().shouldBeRight()

        areaMembers().size shouldBe allMembers.size - 1
        areaMembers().none { it.line != null } shouldBe true
        areas().size shouldBe allAreas.size
    }

    test("a member gaining a line is replaced: the old row is deleted and the new one inserted") {
        stubScenario()
        job().run().shouldBeRight()

        stubScenarioWith(
            areaMembers = scenarioMemberJson.map {
                if (it.jsonObject["area_mrid"]!!.jsonPrimitive.content == FRUKTLAND) {
                    member(FRUKTLAND, GLASS, LINE2)
                } else {
                    it
                }
            },
        )
        job().run().shouldBeRight()

        areaMembers() shouldBe (scenarioMembers.filter { it.area == BOBLELAND } + Member(FRUKTLAND, GLASS, LINE2)).sorted()
    }

    test("a member referencing an unknown line is ignored") {
        stubScenario()
        job().run().shouldBeRight()

        stubScenarioWith(
            areaMembers = scenarioMemberJson + member(FRUKTLAND, KOPP, "11100001-0000-4000-8000-0000000000ff"),
        )
        job().run().shouldBeRight()

        areaMembers() shouldBe scenarioMembers
    }

    test("a member referencing an unknown area or cluster is ignored") {
        stubScenario()
        job().run().shouldBeRight()

        stubScenarioWith(
            areaMembers = scenarioMemberJson +
                member("ae0000ff-0000-4000-8000-0000000000ff", KOPP, null) +
                member(FRUKTLAND, "b10000ff-0000-4000-8000-0000000000ff", null),
        )
        job().run().shouldBeRight()

        areaMembers() shouldBe scenarioMembers
    }

    test("too few areas in the source is rejected and flex is left untouched") {
        stubScenario()
        job().run().shouldBeRight()

        stubScenarioWith(areas = listOf(area(BOBLELAND, "Bobleland")), areaMembers = emptyList())
        job().run().shouldBeLeft().shouldBeInstanceOf<JobError.DatabaseError>()

        areas() shouldBe listOf(BOBLELAND to "Bobleland", FRUKTLAND to "Fruktland")
        areaMembers() shouldBe scenarioMembers
    }

    test("too few area members in the source is rejected and flex is left untouched") {
        stubScenario()
        job().run().shouldBeRight()

        stubScenarioWith(areaMembers = scenarioMemberJson.take(1))
        job().run().shouldBeLeft().shouldBeInstanceOf<JobError.DatabaseError>()

        areaMembers() shouldBe scenarioMembers
    }

    test("duplicate area members in the source are rejected") {
        stubScenario()

        stubScenarioWith(areaMembers = scenarioMemberJson + scenarioMemberJson.first())
        job().run().shouldBeLeft().shouldBeInstanceOf<JobError.DatabaseError>()

        areas() shouldBe emptyList()
        areaMembers() shouldBe emptyList()
    }

    test("null areas and area members skip their sync, the rest is still loaded") {
        stubScenarioWithout("areas", "area_members")

        job().run().shouldBeRight()

        clusters().size shouldBe 3
        substations().size shouldBe 7
        lines().size shouldBe 2
        areas() shouldBe emptyList()
        areaMembers() shouldBe emptyList()
        query("SELECT count(*) FROM staging.area") { it.getInt(1) } shouldBe listOf(0)
    }

    test("null areas only skips the whole area sync") {
        stubScenarioWithout("areas")

        job().run().shouldBeRight()

        substations().size shouldBe 7
        areas() shouldBe emptyList()
        areaMembers() shouldBe emptyList()
    }

    test("null area members only skips the whole area sync") {
        stubScenarioWithout("area_members")

        job().run().shouldBeRight()

        substations().size shouldBe 7
        areas() shouldBe emptyList()
        areaMembers() shouldBe emptyList()
    }

    test("null areas and area members leave previously synced areas untouched") {
        stubScenario()
        job().run().shouldBeRight()

        stubScenarioWithout("areas", "area_members")
        job().run().shouldBeRight()

        areas() shouldBe listOf(BOBLELAND to "Bobleland", FRUKTLAND to "Fruktland")
        areaMembers() shouldBe scenarioMembers
    }

    test("empty (non-null) areas and area members are rejected as too few") {
        stubScenario()
        job().run().shouldBeRight()

        stubScenarioWith(areas = emptyList(), areaMembers = emptyList())
        job().run().shouldBeLeft().shouldBeInstanceOf<JobError.DatabaseError>()

        areas() shouldBe listOf(BOBLELAND to "Bobleland", FRUKTLAND to "Fruktland")
    }

    test("an adapter failure is returned as an error and flex is left untouched") {
        AdapterWireMockServer.stubFor(
            get(urlPathEqualTo("/grid_model")).willReturn(aResponse().withStatus(500)),
        )

        job().run().shouldBeLeft().shouldBeInstanceOf<JobError.HttpClientError>()

        substations() shouldBe emptyList()
    }
})

private data class Member(val area: String, val cluster: String, val line: String?) : Comparable<Member> {
    override fun compareTo(other: Member) =
        compareValuesBy(this, other, { it.area }, { it.cluster }, { it.line ?: "" })
}

private fun scenarioJson() =
    Thread.currentThread().contextClassLoader
        .getResource("wiremock/adapter/__files/grid-model-200.json")!!.readText()

private val scenarioRoot get() = Json.parseToJsonElement(scenarioJson()).jsonObject

private val scenarioAreas get() = scenarioRoot["areas"]!!.jsonArray.toList()

private val scenarioMemberJson get() = scenarioRoot["area_members"]!!.jsonArray.toList()

private val scenarioMembers = listOf(
    Member(BOBLELAND, KRUS, null),
    Member(BOBLELAND, KRUS, LINE1),
    Member(BOBLELAND, KOPP, null),
    Member(FRUKTLAND, GLASS, null),
).sorted()

private fun area(mrid: String, name: String): JsonElement = buildJsonObject {
    put("mrid", JsonPrimitive(mrid))
    put("name", JsonPrimitive(name))
}

private fun member(area: String, cluster: String, line: String?): JsonElement = buildJsonObject {
    put("area_mrid", JsonPrimitive(area))
    put("substation_cluster_mrid", JsonPrimitive(cluster))
    if (line != null) put("line_mrid", JsonPrimitive(line))
}

private fun areas(): List<Pair<String, String>> =
    query("SELECT business_id, name FROM flex.area ORDER BY business_id") { it.getString(1) to it.getString(2) }

private fun areaMembers(): List<Member> =
    query(
        """
        SELECT a.business_id, sc.business_id, l.business_id
        FROM flex.area_member AS am
            INNER JOIN flex.area AS a ON a.id = am.area_id
            INNER JOIN flex.substation_cluster AS sc ON sc.id = am.substation_cluster_id
            LEFT JOIN flex.line AS l ON l.id = am.line_id
        """.trimIndent(),
    ) { Member(it.getString(1), it.getString(2), it.getString(3)) }.sorted()

private fun rows(table: String): List<Row> =
    query("SELECT business_id, name, status FROM flex.$table ORDER BY business_id") {
        Row(it.getString(1), it.getString(2), it.getString(3))
    }

private fun clusters() = rows("substation_cluster")

private fun substations() = rows("substation")

private fun lines() = rows("line")

private fun recordTimes(): List<String> =
    listOf("substation_cluster", "substation", "line", "area", "area_member").flatMap { table ->
        query("SELECT id || ' ' || lower(record_time_range) FROM flex.$table ORDER BY id") {
            it.getString(1)
        }
    }

private fun <T> query(sql: String, mapper: (ResultSet) -> T): List<T> =
    PostgresTestContainer.withConnection { conn ->
        conn.createStatement().use { stmt ->
            stmt.executeQuery(sql).use { rs -> buildList { while (rs.next()) add(mapper(rs)) } }
        }
    }
