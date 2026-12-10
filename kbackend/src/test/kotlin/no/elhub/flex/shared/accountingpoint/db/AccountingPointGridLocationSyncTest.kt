package no.elhub.flex.shared.accountingpoint.db

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.testutil.uniqueGsrn
import java.sql.Connection
import java.util.UUID

/**
 * Tests the system guessing of accounting point grid locations done by
 * `flex.accounting_point_grid_location_sync()`, in particular that no guess is made
 * (and former guesses are removed) when the nearest substation lies in a substation
 * cluster divided between several grid areas.
 */
@Suppress("MagicNumber")
class AccountingPointGridLocationSyncTest : FunSpec({

    beforeTest {
        PostgresTestContainer.withConnection { conn ->
            conn.createStatement().use {
                it.execute(
                    "TRUNCATE flex.accounting_point, flex.substation, flex.substation_cluster, flex.area CASCADE",
                )
            }
        }
    }

    context("guessing") {

        test("guesses the nearest active transformer") {
            // given
            val near = seedSubstation(lon = 10.0, name = "Near")
            seedSubstation(lon = 11.0, name = "Far")
            val ap = seedAccountingPoint(lon = 10.01)

            // when
            runSync()

            // then
            readLocation(ap) shouldBe SeededLocation(near.businessId, "Near", "system", "guessed")
        }

        test("guesses when the cluster has no area members") {
            // given
            val sub = seedSubstation(lon = 10.0)
            val ap = seedAccountingPoint(lon = 10.0)

            // when
            runSync()

            // then
            readLocation(ap)?.businessId shouldBe sub.businessId
        }

        test("guesses when the cluster is a member of a single area") {
            // given
            val sub = seedSubstation(lon = 10.0)
            seedAreaMember(seedArea(), sub.clusterId)
            val ap = seedAccountingPoint(lon = 10.0)

            // when
            runSync()

            // then
            readLocation(ap)?.businessId shouldBe sub.businessId
        }

        test("guesses when several area members of the cluster belong to the same area") {
            // given
            val sub = seedSubstation(lon = 10.0)
            val otherCluster = seedSubstation(lon = 12.0).clusterId
            val area = seedArea()
            seedAreaMember(area, sub.clusterId)
            seedAreaMember(area, sub.clusterId, lineId = seedLine(sub.clusterId, otherCluster))
            val ap = seedAccountingPoint(lon = 10.0)

            // when
            runSync()

            // then
            readLocation(ap)?.businessId shouldBe sub.businessId
        }

        test("makes no guess when the nearest cluster is divided between several areas") {
            // given
            val sub = seedSubstation(lon = 10.0)
            seedAreaMember(seedArea(), sub.clusterId)
            seedAreaMember(seedArea(), sub.clusterId)
            val ap = seedAccountingPoint(lon = 10.0)

            // when
            runSync()

            // then
            readLocation(ap) shouldBe null
        }

        test("does not fall back to the next nearest substation when the nearest cluster is divided") {
            // given
            val split = seedSubstation(lon = 10.0, name = "Split")
            seedAreaMember(seedArea(), split.clusterId)
            seedAreaMember(seedArea(), split.clusterId)
            seedSubstation(lon = 10.5, name = "Next")
            val ap = seedAccountingPoint(lon = 10.0)

            // when
            runSync()

            // then
            readLocation(ap) shouldBe null
        }

        test("only the accounting points near a divided cluster are blocked") {
            // given
            val split = seedSubstation(lon = 10.0)
            seedAreaMember(seedArea(), split.clusterId)
            seedAreaMember(seedArea(), split.clusterId)
            val whole = seedSubstation(lon = 20.0)
            val blockedAp = seedAccountingPoint(lon = 10.0)
            val guessedAp = seedAccountingPoint(lon = 20.0)

            // when
            runSync()

            // then
            readLocation(blockedAp) shouldBe null
            readLocation(guessedAp)?.businessId shouldBe whole.businessId
        }

        test("makes no guess without a location on the accounting point") {
            // given
            seedSubstation(lon = 10.0)
            val ap = seedAccountingPoint(lon = null)

            // when
            runSync()

            // then
            readLocation(ap) shouldBe null
        }

        test("ignores inactive substations and substations that are not transformers") {
            // given
            seedSubstation(lon = 10.0, status = "inactive")
            seedSubstation(lon = 10.0, kind = "junction")
            val active = seedSubstation(lon = 15.0, name = "Active transformer")
            val ap = seedAccountingPoint(lon = 10.0)

            // when
            runSync()

            // then
            readLocation(ap)?.businessId shouldBe active.businessId
        }
    }

    context("former guesses") {

        test("a guess is replaced when the nearest substation changes") {
            // given
            val first = seedSubstation(lon = 10.0)
            val ap = seedAccountingPoint(lon = 10.0001)
            runSync()
            readLocation(ap)?.businessId shouldBe first.businessId

            // when
            val closer = seedSubstation(lon = 10.0001)
            runSync()

            // then
            readLocation(ap)?.businessId shouldBe closer.businessId
        }

        test("a guess is deleted when its cluster becomes divided between several areas") {
            // given
            val sub = seedSubstation(lon = 10.0)
            val ap = seedAccountingPoint(lon = 10.0)
            runSync()
            readLocation(ap)?.businessId shouldBe sub.businessId

            // when
            seedAreaMember(seedArea(), sub.clusterId)
            seedAreaMember(seedArea(), sub.clusterId)
            runSync()

            // then
            readLocation(ap) shouldBe null
        }

        test("a guess is deleted when the nearest substation becomes one in a divided cluster") {
            // given
            val first = seedSubstation(lon = 10.0, name = "First")
            val ap = seedAccountingPoint(lon = 10.0001)
            runSync()
            readLocation(ap)?.businessId shouldBe first.businessId

            // when
            val closerInSplitCluster = seedSubstation(lon = 10.0001, name = "Closer, in divided cluster")
            seedAreaMember(seedArea(), closerInSplitCluster.clusterId)
            seedAreaMember(seedArea(), closerInSplitCluster.clusterId)
            runSync()

            // then
            readLocation(ap) shouldBe null
        }

        test("a guess is deleted when the accounting point loses its location") {
            // given
            seedSubstation(lon = 10.0)
            val ap = seedAccountingPoint(lon = 10.0)
            runSync()
            readLocation(ap)?.source shouldBe "system"

            // when
            setAccountingPointLocation(ap, lon = null)
            runSync()

            // then
            readLocation(ap) shouldBe null
        }

        test("a guess is deleted when no active transformer is left") {
            // given
            val sub = seedSubstation(lon = 10.0)
            val ap = seedAccountingPoint(lon = 10.0)
            runSync()
            readLocation(ap)?.businessId shouldBe sub.businessId

            // when
            setSubstationStatus(sub.businessId, "inactive")
            runSync()

            // then
            readLocation(ap) shouldBe null
        }

        test("the guess comes back when the cluster is no longer divided") {
            // given
            val sub = seedSubstation(lon = 10.0)
            seedAreaMember(seedArea(), sub.clusterId)
            val secondMember = seedAreaMember(seedArea(), sub.clusterId)
            val ap = seedAccountingPoint(lon = 10.0)
            runSync()
            readLocation(ap) shouldBe null

            // when
            deleteAreaMember(secondMember)
            runSync()

            // then
            readLocation(ap)?.businessId shouldBe sub.businessId
        }
    }

    context("locations not set by the system") {

        withSources.forEach { source ->
            test("a $source location is kept when its cluster is divided") {
                // given
                val sub = seedSubstation(lon = 10.0)
                seedAreaMember(seedArea(), sub.clusterId)
                seedAreaMember(seedArea(), sub.clusterId)
                val ap = seedAccountingPoint(lon = 10.0)
                seedLocation(ap, sub, source)

                // when
                runSync()

                // then
                readLocation(ap)?.source shouldBe source
                readLocation(ap)?.businessId shouldBe sub.businessId
            }

            test("a $source location is kept when the accounting point loses its location") {
                // given
                val sub = seedSubstation(lon = 10.0)
                val ap = seedAccountingPoint(lon = 10.0)
                seedLocation(ap, sub, source)
                setAccountingPointLocation(ap, lon = null)

                // when
                runSync()

                // then
                readLocation(ap)?.source shouldBe source
                readLocation(ap)?.businessId shouldBe sub.businessId
            }

            test("a $source location is not replaced by a closer substation") {
                // given
                val sub = seedSubstation(lon = 10.0)
                val ap = seedAccountingPoint(lon = 10.0)
                seedLocation(ap, sub, source)
                seedSubstation(lon = 10.0, name = "Closer")

                // when
                runSync()

                // then
                readLocation(ap)?.source shouldBe source
                readLocation(ap)?.businessId shouldBe sub.businessId
            }
        }
    }
})

private val withSources = listOf("cso", "so", "grid_model")

private data class SeededSubstation(val businessId: String, val clusterId: Long)

private data class SeededLocation(
    val businessId: String,
    val name: String,
    val source: String,
    val quality: String,
)

private fun <T> inSeedTransaction(block: (Connection) -> T): T =
    PostgresTestContainer.withConnection { conn ->
        conn.autoCommit = false
        conn.createStatement().use { it.execute("SELECT flex.set_entity_party_identity(0, 0, 0)") }
        val result = block(conn)
        conn.commit()
        result
    }

private fun Connection.insertReturningId(sql: String, vararg params: Any): Long =
    prepareStatement(sql).use { stmt ->
        params.forEachIndexed { i, p -> stmt.setObject(i + 1, p) }
        stmt.executeQuery().use { rs ->
            rs.next()
            rs.getLong(1)
        }
    }

private fun Connection.execute(sql: String, vararg params: Any) {
    prepareStatement(sql).use { stmt ->
        params.forEachIndexed { i, p -> stmt.setObject(i + 1, p) }
        stmt.execute()
    }
}

/** Seeds a substation in a cluster of its own, at the given longitude and latitude 60. */
private fun seedSubstation(
    lon: Double,
    name: String = "Substation $lon",
    kind: String = "transformer",
    status: String = "active",
): SeededSubstation =
    inSeedTransaction { conn ->
        val clusterId = conn.insertReturningId(
            """
            INSERT INTO flex.substation_cluster (name, business_id, averaged_position, area)
            VALUES (
                ?, ?,
                ST_SetSRID(ST_MakePoint(?, 60.0), 4326),
                ST_SetSRID(ST_GeomFromText('POLYGON((9 59, 11 59, 11 61, 9 61, 9 59))'), 4326)
            )
            RETURNING id
            """.trimIndent(),
            "$name cluster",
            UUID.randomUUID().toString(),
            lon,
        )
        val businessId = UUID.randomUUID().toString()
        conn.insertReturningId(
            """
            INSERT INTO flex.substation (
                name, business_id, kind, status, primary_concessionaire,
                substation_cluster_id, voltage_levels, position
            )
            VALUES (?, ?, ?, ?, 'concessionaire', ?, ARRAY[132.0], ST_SetSRID(ST_MakePoint(?, 60.0), 4326))
            RETURNING id
            """.trimIndent(),
            name,
            businessId,
            kind,
            status,
            clusterId,
            lon,
        )
        SeededSubstation(businessId, clusterId)
    }

private fun seedAccountingPoint(lon: Double?): Long {
    val id = inSeedTransaction { conn ->
        conn.insertReturningId("INSERT INTO flex.accounting_point (business_id) VALUES (?) RETURNING id", uniqueGsrn())
    }
    if (lon != null) setAccountingPointLocation(id, lon)
    return id
}

private fun setAccountingPointLocation(accountingPointId: Long, lon: Double?) {
    inSeedTransaction { conn ->
        if (lon == null) {
            conn.execute("UPDATE flex.accounting_point SET location = NULL WHERE id = ?", accountingPointId)
        } else {
            conn.execute(
                "UPDATE flex.accounting_point SET location = ST_SetSRID(ST_MakePoint(?, 60.0), 4326) WHERE id = ?",
                lon,
                accountingPointId,
            )
        }
    }
}

private fun setSubstationStatus(businessId: String, status: String) {
    inSeedTransaction { conn ->
        conn.execute("UPDATE flex.substation SET status = ? WHERE business_id = ?", status, businessId)
    }
}

private fun seedArea(): Long =
    inSeedTransaction { conn ->
        conn.insertReturningId(
            "INSERT INTO flex.area (name, business_id) VALUES (?, ?) RETURNING id",
            "Area",
            UUID.randomUUID().toString(),
        )
    }

private fun seedAreaMember(areaId: Long, clusterId: Long, lineId: Long? = null): Long =
    inSeedTransaction { conn ->
        conn.prepareStatement(
            "INSERT INTO flex.area_member (area_id, substation_cluster_id, line_id) VALUES (?, ?, ?) RETURNING id",
        ).use { stmt ->
            stmt.setLong(1, areaId)
            stmt.setLong(2, clusterId)
            if (lineId != null) stmt.setLong(3, lineId) else stmt.setNull(3, java.sql.Types.BIGINT)
            stmt.executeQuery().use { rs ->
                rs.next()
                rs.getLong(1)
            }
        }
    }

private fun deleteAreaMember(id: Long) {
    inSeedTransaction { conn -> conn.execute("DELETE FROM flex.area_member WHERE id = ?", id) }
}

private fun seedLine(fromClusterId: Long, toClusterId: Long): Long =
    inSeedTransaction { conn ->
        conn.insertReturningId(
            """
            INSERT INTO flex.line (name, business_id, from_substation_cluster_id, to_substation_cluster_id, line)
            VALUES (?, ?, ?, ?, ST_SetSRID(ST_GeomFromText('LINESTRING(10 60, 12 60)'), 4326))
            RETURNING id
            """.trimIndent(),
            "Line",
            UUID.randomUUID().toString(),
            fromClusterId,
            toClusterId,
        )
    }

/** A location set by someone else than the system. */
private fun seedLocation(accountingPointId: Long, substation: SeededSubstation, source: String) {
    inSeedTransaction { conn ->
        conn.execute(
            """
            INSERT INTO flex.accounting_point_grid_location (
                accounting_point_id, object_type, business_id, name, nominal_voltage, source, quality
            )
            VALUES (?, 'substation', ?, 'Seeded', 22.0, ?, 'confirmed')
            """.trimIndent(),
            accountingPointId,
            substation.businessId,
            source,
        )
    }
}

private fun runSync() {
    PostgresTestContainer.withConnection { conn ->
        conn.createStatement().use { it.execute("SELECT flex.accounting_point_grid_location_sync()") }
    }
}

private fun readLocation(accountingPointId: Long): SeededLocation? =
    PostgresTestContainer.withConnection { conn ->
        conn.prepareStatement(
            """
            SELECT business_id, name, source, quality
            FROM flex.accounting_point_grid_location
            WHERE accounting_point_id = ?
            """.trimIndent(),
        ).use { stmt ->
            stmt.setLong(1, accountingPointId)
            stmt.executeQuery().use { rs ->
                if (rs.next()) SeededLocation(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)) else null
            }
        }
    }
