package no.elhub.flex.testutil

import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.api.model.dto.generated.models.ControllableUnitRegulationDirection
import no.elhub.flex.api.model.dto.generated.models.ServiceProviderProductApplicationStatus
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupBiddingZone
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupGridPrequalificationStatus
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationStatus
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupStatus
import no.elhub.flex.shared.accountingpoint.model.AccountingPointGridLocationQuality
import no.elhub.flex.shared.accountingpoint.model.AccountingPointGridLocationSource
import no.elhub.flex.shared.auth.FlexPrincipal
import java.sql.Connection
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

private val osloZone: ZoneId = ZoneId.of("Europe/Oslo")

/** The start of the given date in Oslo, which is what the valid times of timelines must be aligned to. */
fun osloMidnight(date: String): Instant = LocalDate.parse(date).atStartOfDay(osloZone).toInstant()

/** Whether database triggers are active while seeding. */
enum class Triggers { ON, OFF }

/** A name of a resource that is renamed over time, and the time from which it was the name, as recorded in the database. */
class NameRevision(val name: String, val recordedFrom: Instant)

/** A seeded system operator party, and a principal that acts as it (resolved through its identity). */
data class SeededSystemOperator(val partyId: Long, val principal: FlexPrincipal, val entityId: Long)

/** A seeded party with an identity, and a principal that acts as it. */
data class SeededParty(val entityId: Long, val partyId: Long, val principal: FlexPrincipal)

/**
 * Someone who calls the API: an identity of [entityId] that has assumed [partyId], or none for a bare entity.
 * [ownerEntityId] is the entity that owns the party. [eid] is what a token refers to.
 */
data class SeededActor(
    val entityId: Long,
    val partyId: Long?,
    val role: String,
    val eid: String,
    val ownerEntityId: Long? = null,
)

/** A controllable unit with the accounting point it is at and the metering grid area of that accounting point. */
class SeededControllableUnit(val id: Long, val accountingPoint: Long, val meteringGridArea: Long)

/** A seeded entity client of [entityId], with the UUID that it is known by outside the database (the `iss` of its grants). */
data class SeededEntityClient(val id: Long, val clientId: String, val entityId: Long)

/** A seeded entity with an identity but no assumed party, and a principal that acts as it. */
data class SeededEntity(val entityId: Long, val principal: FlexPrincipal)

private val orgCounter = AtomicLong(200_000_000L)
private val glnCounter = AtomicLong(20_000_000L)

private fun uniqueOrgNumber(): String = orgCounter.getAndIncrement().toString()

@Suppress("MagicNumber")
fun uniqueGln(): String {
    val prefix = "7081" + glnCounter.getAndIncrement().toString().padStart(8, '0')
    return prefix + gs1CheckDigit(prefix)
}

/**
 * Runs [block] as one transaction with a system identity set, so that seeded rows get a valid `recorded_by`.
 *
 * With [Triggers.OFF] all triggers (including foreign key checks) are disabled for the transaction through
 * `public.disable_triggers()`. Use it when the test only needs rows to exist and not the validation
 * and side effects of the triggers. Unique and check constraints are still enforced.
 *
 * Everything inside one block is committed together, or not at all if the block throws.
 */
fun <T> seed(triggers: Triggers = Triggers.ON, block: SeedScope.() -> T): T =
    PostgresTestContainer.withConnection { conn ->
        conn.autoCommit = false
        conn.createStatement().use { it.execute("SELECT flex.set_entity_party_identity(0, 0, 0)") }
        if (triggers == Triggers.OFF) {
            conn.createStatement().use { it.execute("SELECT public.disable_triggers()") }
        }
        val result = SeedScope(conn).block()
        conn.commit()
        result
    }

/**
 * Empties [tables] and, through CASCADE, every table that references them. Call it from a `beforeEach`
 * with the tables the test class seeds, so that data does not leak from one test into the next.
 */
fun truncate(vararg tables: String) {
    PostgresTestContainer.withConnection { conn ->
        conn.createStatement().use { it.execute("TRUNCATE ${tables.joinToString()} CASCADE") }
    }
}

/**
 * Insert helpers for test data. Every helper inserts one row and returns its id.
 * Values that do not matter to most tests have defaults; pass them when the test depends on them.
 */
@Suppress("TooManyFunctions")
class SeedScope(private val conn: Connection) {

    fun insertAccountingPoint(businessId: String = uniqueGsrn()): Long =
        queryLong("INSERT INTO flex.accounting_point (business_id) VALUES (?) RETURNING id", businessId)

    @Suppress("LongParameterList")
    fun insertGridLocation(
        accountingPointId: Long,
        name: String = "Test Substation",
        businessId: UUID = UUID.randomUUID(),
        nominalVoltage: Double = 22.0,
        source: AccountingPointGridLocationSource = AccountingPointGridLocationSource.CSO,
        quality: AccountingPointGridLocationQuality = AccountingPointGridLocationQuality.CONFIRMED,
    ): Long =
        queryLong(
            """
            INSERT INTO flex.accounting_point_grid_location (
                accounting_point_id, object_type, business_id, name, nominal_voltage, source, quality
            )
            VALUES (?, 'substation', ?, ?, ?, ?, ?)
            RETURNING id
            """.trimIndent(),
            accountingPointId,
            businessId.toString(),
            name,
            nominalVoltage,
            source.name.lowercase(),
            quality.name.lowercase(),
        )

    /**
     * Renames the grid location, which archives the previous revision in the history. A revision is only archived when
     * the change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun renameGridLocation(id: Long, name: String) {
        conn.prepareStatement("UPDATE flex.accounting_point_grid_location SET name = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, name)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /**
     * Seeds an accounting point in a new metering grid area, which the system operator [owner] owns from 2024-01-01.
     * That makes [owner] the CSO of the accounting point.
     */
    fun insertAccountingPointOwnedBy(owner: Long): Long {
        val meteringGridArea = insertMeteringGridArea()
        insertMeteringGridAreaSystemOperator(meteringGridArea, owner)
        return insertAccountingPoint().also { insertAccountingPointMeteringGridArea(it, meteringGridArea) }
    }

    /**
     * Puts a controllable unit at the accounting point in a new service providing group, and returns the group.
     * This is the chain that links the accounting point to the system operators that the group is prequalified or
     * has applied for:
     *
     *     accounting point <- controllable unit <- membership -> service providing group
     *                                                              |- grid prequalification: impacted system operator (ISO)
     *                                                              `- product application: procuring system operator (PSO)
     *
     * Seed it with [Triggers.OFF]. The triggers would require what the policies do not read: an active unit with a
     * contract, an end user and a technical resource, and for a product application also an active group, a product
     * type that the system operator has activated and a qualified service provider application.
     */
    fun insertGroupWithControllableUnitAt(accountingPoint: Long): Long {
        val group = insertServiceProvidingGroup(insertParty(TestPartyRole.SP, "Group SP"))
        insertMembership(insertControllableUnit(accountingPoint), group)
        return group
    }

    /** Inserts a substation, with a cluster of its own, and returns its business ID. Grid locations refer to it. */
    fun insertSubstation(): UUID {
        val businessId = UUID.randomUUID()
        val clusterId = queryLong(
            """
            INSERT INTO flex.substation_cluster (name, business_id, averaged_position, area)
            VALUES (
                ?,
                ?,
                ST_SetSRID(ST_MakePoint(10.0, 60.0), 4326),
                ST_SetSRID(ST_GeomFromText('POLYGON((9 59, 11 59, 11 61, 9 61, 9 59))'), 4326)
            )
            RETURNING id
            """.trimIndent(),
            "Test substation cluster",
            UUID.randomUUID().toString(),
        )
        queryLong(
            """
            INSERT INTO flex.substation (
                name, business_id, kind, primary_concessionaire, substation_cluster_id, voltage_levels, position
            )
            VALUES (?, ?, 'transformer', 'concessionaire', ?, ARRAY[132.0], ST_SetSRID(ST_MakePoint(10.0, 60.0), 4326))
            RETURNING id
            """.trimIndent(),
            "Test substation",
            businessId.toString(),
            clusterId,
        )
        return businessId
    }

    fun insertControllableUnit(
        accountingPointId: Long,
        name: String = "Test CU",
        startDate: LocalDate = LocalDate.of(2024, 1, 1),
        regulationDirection: ControllableUnitRegulationDirection = ControllableUnitRegulationDirection.BOTH,
        status: String = "new",
        maximumActivePower: Double = 1.0,
        businessId: String = UUID.randomUUID().toString(),
    ): Long =
        queryLong(
            """
            INSERT INTO flex.controllable_unit (
                business_id, name, start_date, regulation_direction, maximum_active_power, accounting_point_id, status
            )
            VALUES (?::uuid, ?, ?::date, ?, ?, ?, ?)
            RETURNING id
            """.trimIndent(),
            businessId,
            name,
            startDate.toString(),
            regulationDirection.value,
            maximumActivePower,
            accountingPointId,
            status,
        )

    /**
     * Changes the contract reference of the contract, which archives the previous revision in the history. A revision is
     * only archived when the change is made in another transaction than the insert, so call this in a [seed] block of
     * its own.
     */
    fun renameContract(id: Long, contractReference: String) {
        conn.prepareStatement("UPDATE flex.controllable_unit_service_provider SET contract_reference = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, contractReference)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    fun insertTechnicalResource(
        controllableUnitId: Long,
        name: String = "Test TR",
        technology: List<String> = listOf("other.consumption"),
        maximumActivePower: Double = 1.0,
    ): Long =
        queryLong(
            """
            INSERT INTO flex.technical_resource (name, controllable_unit_id, technology, maximum_active_power, device_type)
            VALUES (?, ?, ?::text[], ?, 'other')
            RETURNING id
            """.trimIndent(),
            name,
            controllableUnitId,
            conn.createArrayOf("text", technology.toTypedArray()),
            maximumActivePower,
        )

    /** Deletes the technical resource, which moves it to the history. Seed with [Triggers.ON], so that the audit trigger runs. */
    fun deleteTechnicalResource(id: Long) {
        conn.prepareStatement("DELETE FROM flex.technical_resource WHERE id = ?").use { stmt ->
            stmt.setLong(1, id)
            stmt.executeUpdate()
        }
    }

    /**
     * Renames the technical resource, which archives the previous revision in the history. A revision is only archived
     * when the change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun renameTechnicalResource(id: Long, name: String) {
        conn.prepareStatement("UPDATE flex.technical_resource SET name = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, name)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /**
     * Seeds a technical resource as if it had been renamed through the [revisions], which must be in order. The last
     * revision is the current record, and the earlier ones are in the history, each until the next one was recorded.
     *
     * Seed it with [Triggers.OFF]: the audit triggers would record every revision at the time of the seeding, but
     * the policies compare the time a revision was recorded to the period that a party was related to the unit.
     */
    fun insertTechnicalResourceWithRevisions(controllableUnitId: Long, revisions: List<NameRevision>): Long {
        val current = revisions.last()
        val id = queryLong(
            """
            INSERT INTO flex.technical_resource (
                name, controllable_unit_id, technology, maximum_active_power, device_type, record_time_range
            )
            VALUES (?, ?, '{other.consumption}', 1.0, 'other', tstzrange(?::timestamptz, null, '[)'))
            RETURNING id
            """.trimIndent(),
            current.name,
            controllableUnitId,
            current.recordedFrom.atOffset(ZoneOffset.UTC),
        )
        revisions.zipWithNext().forEach { (revision, next) ->
            queryLong(
                """
                INSERT INTO flex.technical_resource_history (
                    id, name, controllable_unit_id, technology, category, maximum_active_power, device_type, record_time_range,
                    recorded_by, replaced_by
                )
                VALUES (?, ?, ?, '{other.consumption}', '{}', 1.0, 'other', tstzrange(?::timestamptz, ?::timestamptz, '[)'), 0, 0)
                RETURNING history_id
                """.trimIndent(),
                id,
                revision.name,
                controllableUnitId,
                revision.recordedFrom.atOffset(ZoneOffset.UTC),
                next.recordedFrom.atOffset(ZoneOffset.UTC),
            )
        }
        return id
    }

    /**
     * Seeds a controllable unit at a new accounting point in the [priceArea], with a contract for the [serviceProvider]
     * from [contractFrom] to [contractTo]. The end user of the contract owns the accounting point. The unit is still
     * new, so call [activateControllableUnit] before it is added to a service providing group.
     */
    fun insertControllableUnitWithContract(
        serviceProvider: Long,
        priceArea: String = "NO3",
        contractFrom: Instant = osloMidnight("2024-01-01"),
        contractTo: Instant? = null,
    ): SeededControllableUnit {
        val unit = insertControllableUnitAtNewAccountingPoint()
        insertMeteringGridAreaPriceArea(unit.meteringGridArea, priceArea)
        val endUser = insertParty(TestPartyRole.EU, "EU of the contract")
        insertAccountingPointEndUser(unit.accountingPoint, endUser)
        insertControllableUnitServiceProvider(unit.id, serviceProvider, endUser, validFrom = contractFrom, validTo = contractTo)
        return unit
    }

    /**
     * Seeds a controllable unit at a new accounting point, in a new metering grid area. With [revisions] the unit has been
     * renamed through them, see [insertControllableUnitWithRevisions], and must be seeded with `Triggers.OFF`.
     */
    fun insertControllableUnitAtNewAccountingPoint(revisions: List<NameRevision>? = null): SeededControllableUnit {
        val meteringGridArea = insertMeteringGridArea()
        val accountingPoint = insertAccountingPoint()
        insertAccountingPointMeteringGridArea(accountingPoint, meteringGridArea)
        val unit = revisions?.let { insertControllableUnitWithRevisions(accountingPoint, it) } ?: insertControllableUnit(accountingPoint)
        return SeededControllableUnit(unit, accountingPoint, meteringGridArea)
    }

    /**
     * Relates the [party], which has the given [role], to the [unit] from [validFrom] to [validTo] (open-ended when null).
     * The party is the end user or the energy supplier of the accounting point, its balance responsible party (through a
     * new energy supplier), or the service provider with a contract on the unit.
     *
     * A contract needs an end user that owns the accounting point, so the service provider's contract has a new end user
     * from 2024-01-01, which is why the period of a service provider can not start before that.
     */
    fun insertPartyRelatedToControllableUnit(
        role: TestPartyRole,
        party: Long,
        unit: SeededControllableUnit,
        validFrom: Instant = osloMidnight("2024-01-01"),
        validTo: Instant? = null,
    ) {
        when (role) {
            TestPartyRole.EU -> insertAccountingPointEndUser(unit.accountingPoint, party, validFrom, validTo)

            TestPartyRole.ES -> insertAccountingPointEnergySupplier(unit.accountingPoint, party, validFrom, validTo)

            TestPartyRole.BRP -> {
                val energySupplier = insertParty(TestPartyRole.ES, "ES of the BRP")
                insertAccountingPointEnergySupplier(unit.accountingPoint, energySupplier, validFrom, validTo)
                insertEnergySupplierBalanceResponsibility(unit.meteringGridArea, energySupplier, party)
            }

            TestPartyRole.SP -> {
                val endUser = insertParty(TestPartyRole.EU, "EU of the contract")
                insertAccountingPointEndUser(unit.accountingPoint, endUser)
                insertControllableUnitServiceProvider(unit.id, party, endUser, validFrom = validFrom, validTo = validTo)
            }

            else -> error("A $role is not related to a controllable unit through its accounting point")
        }
    }

    /**
     * Seeds a controllable unit as if it had been renamed through the [revisions], with the same rules as
     * [insertTechnicalResourceWithRevisions]: seed it with [Triggers.OFF].
     */
    fun insertControllableUnitWithRevisions(accountingPointId: Long, revisions: List<NameRevision>): Long {
        val current = revisions.last()
        val columns = "business_id, name, status, regulation_direction, maximum_active_power, accounting_point_id, created_by_party_id"
        val id = queryLong(
            """
            INSERT INTO flex.controllable_unit ($columns, record_time_range)
            VALUES (?::uuid, ?, 'new', 'both', 1.0, ?, 0, tstzrange(?::timestamptz, null, '[)'))
            RETURNING id
            """.trimIndent(),
            UUID.randomUUID().toString(),
            current.name,
            accountingPointId,
            current.recordedFrom.atOffset(ZoneOffset.UTC),
        )
        val businessId = queryString("SELECT business_id::text FROM flex.controllable_unit WHERE id = ?", id)
        revisions.zipWithNext().forEach { (revision, next) ->
            queryLong(
                """
                INSERT INTO flex.controllable_unit_history (
                    id, $columns, is_small, record_time_range, recorded_by, replaced_by
                )
                VALUES (?, ?::uuid, ?, 'new', 'both', 1.0, ?, 0, true, tstzrange(?::timestamptz, ?::timestamptz, '[)'), 0, 0)
                RETURNING history_id
                """.trimIndent(),
                id,
                businessId,
                revision.name,
                accountingPointId,
                revision.recordedFrom.atOffset(ZoneOffset.UTC),
                next.recordedFrom.atOffset(ZoneOffset.UTC),
            )
        }
        return id
    }

    /**
     * Renames the controllable unit, which archives the previous revision in the history. A revision is only archived
     * when the change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun renameControllableUnit(id: Long, name: String) {
        conn.prepareStatement("UPDATE flex.controllable_unit SET name = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, name)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /**
     * Makes the controllable unit active, which needs a technical resource, so this seeds one with the given
     * [technicalResourcePower]. A unit whose own maximum active power (1.0) exceeds the power of its technical
     * resources cannot become a member of a service providing group.
     */
    fun activateControllableUnit(id: Long, technicalResourcePower: Double = 1.0) {
        insertTechnicalResource(id, maximumActivePower = technicalResourcePower)
        conn.prepareStatement("UPDATE flex.controllable_unit SET status = 'active' WHERE id = ?").use { stmt ->
            stmt.setLong(1, id)
            stmt.executeUpdate()
        }
    }

    /** A suspension of the controllable unit by the impacted system operator. The unit must be active. */
    fun insertControllableUnitSuspension(
        controllableUnitId: Long,
        impactedSystemOperatorId: Long,
        reason: String = "other",
    ): Long =
        queryLong(
            "INSERT INTO flex.controllable_unit_suspension (controllable_unit_id, impacted_system_operator_id, reason) " +
                "VALUES (?, ?, ?) RETURNING id",
            controllableUnitId,
            impactedSystemOperatorId,
            reason,
        )

    /**
     * Changes the reason of the suspension, which archives the previous revision in the history. A revision is only
     * archived when the change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun changeSuspensionReason(id: Long, reason: String) {
        conn.prepareStatement("UPDATE flex.controllable_unit_suspension SET reason = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, reason)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /** A comment on the suspension, written by the identity [createdBy]. [visibility] is `same_party` or `any_involved_party`. */
    fun insertControllableUnitSuspensionComment(
        suspensionId: Long,
        createdBy: SeededActor,
        visibility: String,
        content: String = "Test comment",
    ): Long = insertComment("controllable_unit_suspension_comment", "controllable_unit_suspension_id", suspensionId, createdBy, visibility, content)

    /**
     * Changes the content of the comment, which archives the previous revision in the history. A revision is only
     * archived when the change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun changeCommentContent(id: Long, content: String) = changeContent("controllable_unit_suspension_comment", id, content)

    /** A comment on the grid prequalification, written by [createdBy]. [visibility] is `same_party` or `any_involved_party`. */
    fun insertGridPrequalificationComment(
        gridPrequalificationId: Long,
        createdBy: SeededActor,
        visibility: String,
        content: String = "Test comment",
    ): Long = insertComment(
        "service_providing_group_grid_prequalification_comment",
        "service_providing_group_grid_prequalification_id",
        gridPrequalificationId,
        createdBy,
        visibility,
        content,
    )

    /** Changes the content of the comment, which archives the revision. Call it in a [seed] block of its own. */
    fun changeGridPrequalificationCommentContent(id: Long, content: String) =
        changeContent("service_providing_group_grid_prequalification_comment", id, content)

    /** A comment on the grid suspension, written by [createdBy]. [visibility] is `same_party` or `any_involved_party`. */
    fun insertGridSuspensionComment(
        gridSuspensionId: Long,
        createdBy: SeededActor,
        visibility: String,
        content: String = "Test comment",
    ): Long = insertComment(
        "service_providing_group_grid_suspension_comment",
        "service_providing_group_grid_suspension_id",
        gridSuspensionId,
        createdBy,
        visibility,
        content,
    )

    /** Changes the content of the comment, which archives the revision. Call it in a [seed] block of its own. */
    fun changeGridSuspensionCommentContent(id: Long, content: String) =
        changeContent("service_providing_group_grid_suspension_comment", id, content)

    /** A comment on the product application of a group, written by [createdBy]. [visibility] is `same_party` or `any_involved_party`. */
    fun insertServiceProvidingGroupProductApplicationComment(
        productApplicationId: Long,
        createdBy: SeededActor,
        visibility: String,
        content: String = "Test comment",
    ): Long = insertComment(
        "service_providing_group_product_application_comment",
        "service_providing_group_product_application_id",
        productApplicationId,
        createdBy,
        visibility,
        content,
    )

    /** Changes the content of the comment, which archives the revision. Call it in a [seed] block of its own. */
    fun changeServiceProvidingGroupProductApplicationCommentContent(id: Long, content: String) =
        changeContent("service_providing_group_product_application_comment", id, content)

    /** A comment on the product suspension of a group, written by [createdBy]. [visibility] is `same_party` or `any_involved_party`. */
    fun insertServiceProvidingGroupProductSuspensionComment(
        productSuspensionId: Long,
        createdBy: SeededActor,
        visibility: String,
        content: String = "Test comment",
    ): Long = insertComment(
        "service_providing_group_product_suspension_comment",
        "service_providing_group_product_suspension_id",
        productSuspensionId,
        createdBy,
        visibility,
        content,
    )

    /** Changes the content of the comment, which archives the revision. Call it in a [seed] block of its own. */
    fun changeServiceProvidingGroupProductSuspensionCommentContent(id: Long, content: String) =
        changeContent("service_providing_group_product_suspension_comment", id, content)

    /** A comment on the product application of a service provider, written by [createdBy]. [visibility] is `same_party` or `any_involved_party`. */
    fun insertServiceProviderProductApplicationComment(
        productApplicationId: Long,
        createdBy: SeededActor,
        visibility: String,
        content: String = "Test comment",
    ): Long = insertComment(
        "service_provider_product_application_comment",
        "service_provider_product_application_id",
        productApplicationId,
        createdBy,
        visibility,
        content,
    )

    /** Changes the content of the comment, which archives the revision. Call it in a [seed] block of its own. */
    fun changeServiceProviderProductApplicationCommentContent(id: Long, content: String) =
        changeContent("service_provider_product_application_comment", id, content)

    /** A comment on the product suspension of a service provider, written by [createdBy]. [visibility] is `same_party` or `any_involved_party`. */
    fun insertServiceProviderProductSuspensionComment(
        productSuspensionId: Long,
        createdBy: SeededActor,
        visibility: String,
        content: String = "Test comment",
    ): Long = insertComment(
        "service_provider_product_suspension_comment",
        "service_provider_product_suspension_id",
        productSuspensionId,
        createdBy,
        visibility,
        content,
    )

    /** Changes the content of the comment, which archives the revision. Call it in a [seed] block of its own. */
    fun changeServiceProviderProductSuspensionCommentContent(id: Long, content: String) =
        changeContent("service_provider_product_suspension_comment", id, content)

    @Suppress("LongParameterList")
    private fun insertComment(table: String, parentColumn: String, parentId: Long, createdBy: SeededActor, visibility: String, content: String): Long =
        queryLong(
            "INSERT INTO flex.$table ($parentColumn, visibility, content, created_by) " +
                "VALUES (?, ?, ?, (SELECT id FROM flex.identity WHERE eid = ?::uuid)) RETURNING id",
            parentId,
            visibility,
            content,
            createdBy.eid,
        )

    private fun changeContent(table: String, id: Long, content: String) {
        conn.prepareStatement("UPDATE flex.$table SET content = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, content)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /** Changes the visibility of the comment, which archives the previous revision. Call it in a [seed] block of its own. */
    fun changeCommentVisibility(id: Long, visibility: String) {
        conn.prepareStatement("UPDATE flex.controllable_unit_suspension_comment SET visibility = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, visibility)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /** Inserts an organisation entity and a party of the given type, returning the entity id and party id. */
    private fun insertEntityAndParty(name: String, type: String, role: String): Pair<Long, Long> {
        val entityId = queryLong(
            "INSERT INTO flex.entity (name, type, business_id, business_id_type) " +
                "VALUES (?, 'organisation', ?, 'org') RETURNING id",
            "$name - ENT",
            uniqueOrgNumber(),
        )
        return entityId to insertParty(entityId, name, type, role)
    }

    /** Inserts a party owned by [ownerEntityId], with a business id that fits the [type]. */
    fun insertParty(ownerEntityId: Long, name: String, type: String, role: String): Long {
        val (businessId, businessIdType) = when (type) {
            "end_user" -> UUID.randomUUID().toString() to "uuid"
            "organisation" -> uniqueOrgNumber() to "org"
            else -> uniqueGln() to "gln"
        }
        return queryLong(
            "INSERT INTO flex.party (entity_id, name, type, role, business_id, business_id_type) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING id",
            ownerEntityId,
            name,
            type,
            role,
            businessId,
            businessIdType,
        )
    }

    /** Inserts an entity of any type, with the given business id. */
    fun insertEntity(name: String, type: String, businessId: String, businessIdType: String): Long =
        queryLong(
            "INSERT INTO flex.entity (name, type, business_id, business_id_type) VALUES (?, ?, ?, ?) RETURNING id",
            name,
            type,
            businessId,
            businessIdType,
        )

    /** Inserts an identity and returns its external id. */
    fun insertIdentity(entityId: Long, partyId: Long? = null, clientId: Long? = null): String =
        conn.prepareStatement(
            "INSERT INTO flex.identity (entity_id, party_id, client_id) VALUES (?, ?, ?) RETURNING eid::text",
        ).use { stmt ->
            stmt.setLong(1, entityId)
            stmt.setObject(2, partyId)
            stmt.setObject(3, clientId)
            stmt.executeQuery().use { rs ->
                rs.next()
                rs.getString(1)
            }
        }

    /**
     * Inserts a party of [role] with an actor that has assumed it. By default the party is owned by a new
     * organisation entity and the actor is a new person entity; pass [ownerEntityId] or [entityId] to reuse entities.
     * As in production, the actor's entity is a member of the party, with [scopes], unless [member] is false.
     * With [clientId] the actor acts as that entity client, which makes it a non-human actor.
     */
    fun insertActor(
        role: TestPartyRole,
        name: String = "Test ${role.abbreviation}",
        ownerEntityId: Long = insertOrganisationEntity("$name - ENT"),
        entityId: Long = insertPersonEntity("$name - person"),
        member: Boolean = true,
        scopes: List<String> = listOf("manage:data", "manage:auth"),
        clientId: Long? = null,
    ): SeededActor {
        val partyId = insertParty(ownerEntityId, name, role.type, role.role)
        if (member) insertPartyMembership(partyId, entityId, scopes)
        return SeededActor(entityId, partyId, role.role, insertIdentity(entityId, partyId, clientId), ownerEntityId)
    }

    /** Inserts an actor that is a bare entity (the role `flex_entity`). With [clientId] it acts as that entity client. */
    fun insertEntityActor(
        entityId: Long = insertPersonEntity("Test entity"),
        clientId: Long? = null,
    ): SeededActor = SeededActor(entityId, null, "flex_entity", insertIdentity(entityId, null, clientId))

    /** Attaches a file to the product application of a group, and returns the id of the attachment as the API shows it. */
    fun insertServiceProvidingGroupProductApplicationAttachment(applicationId: Long, filename: String = "test.pdf"): Long {
        val attachment = queryLong(
            "INSERT INTO flex.attachment (filename, filename_sanitised, size_bytes) VALUES (?, ?, 1) RETURNING id",
            filename,
            filename,
        )
        return queryLong(
            "INSERT INTO flex.service_providing_group_product_application_attachment " +
                "(service_providing_group_product_application_id, attachment_id) VALUES (?, ?) RETURNING id",
            applicationId,
            attachment,
        )
    }

    /** Records an event, as the lookup of a controllable unit does. The triggers of the resources record the others. */
    fun insertEvent(type: String, sourceResource: String, sourceId: Long, subjectResource: String? = null, subjectId: Long? = null): Long =
        queryLong(
            "INSERT INTO flex.event (type, source_resource, source_id, subject_resource, subject_id) " +
                "VALUES (public.text2ltree(?), ?, ?, ?, ?) RETURNING id",
            type,
            sourceResource,
            sourceId,
            subjectResource,
            subjectId,
        )

    /** Inserts a person entity with a unique email address as business id. */
    fun insertPersonEntity(name: String = "Test person"): Long =
        insertPerson("person-${UUID.randomUUID()}@example.com", name = name)

    /**
     * Renames a party, which archives its previous revision in the history. A revision is only archived when the
     * change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun renameParty(partyId: Long, name: String) {
        conn.prepareStatement("UPDATE flex.party SET name = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, name)
            stmt.setLong(2, partyId)
            stmt.executeUpdate()
        }
    }

    /**
     * Changes the scopes of a party membership, which archives its previous revision in the history. A revision is
     * only archived when the change is made in another transaction than the insert, so call this in a [seed] block
     * of its own.
     */
    fun updatePartyMembershipScopes(membershipId: Long, scopes: List<String>) {
        conn.prepareStatement("UPDATE flex.party_membership SET scopes = ?::flex.scope[] WHERE id = ?").use { stmt ->
            stmt.setString(1, scopes.joinToString(",", "{", "}"))
            stmt.setLong(2, membershipId)
            stmt.executeUpdate()
        }
    }

    /**
     * Inserts an entity client for the entity, restricted to [partyId] if given, with the PEM [publicKey] to verify its
     * grants. The identity of the client is created when the client is first used, like in production.
     */
    fun insertEntityClient(
        entityId: Long = insertOrganisationEntity("Client entity ${UUID.randomUUID()}"),
        name: String = "Test client",
        scopes: List<String> = listOf("manage:data", "manage:auth"),
        partyId: Long? = null,
        publicKey: String? = null,
    ): SeededEntityClient =
        conn.prepareStatement(
            "INSERT INTO flex.entity_client (entity_id, name, scopes, party_id, public_key) " +
                "VALUES (?, ?, ?::flex.scope[], ?, ?) RETURNING id, client_id::text",
        ).use { stmt ->
            stmt.setLong(1, entityId)
            stmt.setString(2, name)
            stmt.setString(3, scopes.joinToString(",", "{", "}"))
            stmt.setObject(4, partyId)
            stmt.setString(5, publicKey)
            stmt.executeQuery().use { rs ->
                rs.next()
                SeededEntityClient(rs.getLong(1), rs.getString(2), entityId)
            }
        }

    fun insertServiceProvider(name: String = "Test SP"): Long =
        insertEntityAndParty(name, "service_provider", "flex_service_provider").second

    /** Inserts a party of the given type and role with an identity, so that a principal for it can be used in RLS and API tests. */
    fun insertPartyWithIdentity(name: String, type: String, role: String): SeededParty {
        val (entityId, partyId) = insertEntityAndParty(name, type, role)
        val eid = conn.prepareStatement(
            "INSERT INTO flex.identity (entity_id, party_id) VALUES (?, ?) RETURNING eid::text",
        ).use { stmt ->
            stmt.setLong(1, entityId)
            stmt.setLong(2, partyId)
            stmt.executeQuery().use { rs ->
                rs.next()
                rs.getString(1)
            }
        }
        return SeededParty(entityId, partyId, FlexPrincipal(role = role, eid = eid))
    }

    /** Inserts a system operator party with an identity, so that a principal for it can be used in RLS tests. */
    fun insertSystemOperator(name: String = "Test SO"): SeededSystemOperator {
        val party = insertPartyWithIdentity(name, "system_operator", "flex_system_operator")
        return SeededSystemOperator(party.partyId, party.principal, party.entityId)
    }

    /** Inserts an organisation entity that is not tied to a party. */
    fun insertOrganisationEntity(name: String = "Org entity ${UUID.randomUUID()}"): Long =
        queryLong(
            "INSERT INTO flex.entity (name, type, business_id, business_id_type) " +
                "VALUES (?, 'organisation', ?, 'org') RETURNING id",
            name,
            uniqueOrgNumber(),
        )

    /** Inserts an entity with an identity that has no party, and a principal that acts as the bare entity. */
    fun insertEntityIdentity(name: String = "Test Entity"): SeededEntity =
        insertIdentityOf(insertOrganisationEntity(name))

    /** Inserts an identity that has no party for an existing entity, and a principal that acts as the bare entity. */
    fun insertIdentityOf(entityId: Long): SeededEntity =
        SeededEntity(entityId, FlexPrincipal(role = "flex_entity", eid = insertIdentity(entityId)))

    /** Deletes the entity client. The identities that were created for it are kept, like when a client is deleted. */
    fun deleteEntityClient(clientId: Long) {
        conn.prepareStatement("DELETE FROM flex.entity_client WHERE id = ?").use { stmt ->
            stmt.setLong(1, clientId)
            stmt.executeUpdate()
        }
    }

    /** Reads the business ID of the party, e.g. its GLN. */
    fun partyBusinessId(partyId: Long): String =
        conn.prepareStatement("SELECT business_id FROM flex.party WHERE id = ?").use { stmt ->
            stmt.setLong(1, partyId)
            stmt.executeQuery().use { rs ->
                rs.next()
                rs.getString(1)
            }
        }

    fun insertFiso(name: String = "Test FISO"): Long =
        insertEntityAndParty(name, "flexibility_information_system_operator", "flex_flexibility_information_system_operator").second

    fun insertServiceProvidingGroup(
        serviceProviderId: Long = insertServiceProvider(),
        name: String = "Test SPG",
        biddingZone: ServiceProvidingGroupBiddingZone = ServiceProvidingGroupBiddingZone.NO3,
        status: ServiceProvidingGroupStatus = ServiceProvidingGroupStatus.NEW,
    ): Long =
        queryLong(
            "INSERT INTO flex.service_providing_group (name, service_provider_id, bidding_zone, status) " +
                "VALUES (?, ?, ?, ?) RETURNING id",
            name,
            serviceProviderId,
            biddingZone.value,
            status.value,
        )

    /**
     * Renames the group, which archives the previous revision in the history. A revision is only archived when the
     * change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun renameServiceProvidingGroup(id: Long, name: String) {
        conn.prepareStatement("UPDATE flex.service_providing_group SET name = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, name)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /** Makes the group active, which needs a member. Call it in a [seed] block of its own, after the membership is added. */
    fun activateServiceProvidingGroup(id: Long) {
        conn.prepareStatement("UPDATE flex.service_providing_group SET status = 'active' WHERE id = ?").use { stmt ->
            stmt.setLong(1, id)
            stmt.executeUpdate()
        }
    }

    /** Adds the controllable unit to the group. A null [validTo] means the membership has no end. */
    fun insertMembership(
        controllableUnitId: Long,
        serviceProvidingGroupId: Long,
        validFrom: Instant = Instant.parse("2024-01-01T00:00:00Z"),
        validTo: Instant? = null,
    ): Long =
        queryLong(
            "INSERT INTO flex.service_providing_group_membership " +
                "(controllable_unit_id, service_providing_group_id, valid_time_range) " +
                "VALUES (?, ?, tstzrange(?::timestamptz, ?::timestamptz, '[)')) RETURNING id",
            controllableUnitId,
            serviceProvidingGroupId,
            validFrom.atOffset(ZoneOffset.UTC),
            validTo?.atOffset(ZoneOffset.UTC),
        )

    /** Ends the membership at [validTo], which is the way a unit leaves a group without the membership being deleted. */
    fun endMembership(membershipId: Long, validTo: Instant) {
        conn.prepareStatement(
            "UPDATE flex.service_providing_group_membership SET valid_time_range = tstzrange(lower(valid_time_range), ?::timestamptz, '[)') WHERE id = ?",
        ).use { stmt ->
            stmt.setObject(1, validTo.atOffset(ZoneOffset.UTC))
            stmt.setLong(2, membershipId)
            stmt.executeUpdate()
        }
    }

    /**
     * Deletes the membership. Seed with [Triggers.ON] so that the audit trigger moves the deleted row
     * to the history table, like it does when a user removes the CU from the group.
     */
    fun deleteMembership(membershipId: Long) {
        conn.prepareStatement("DELETE FROM flex.service_providing_group_membership WHERE id = ?").use { stmt ->
            stmt.setLong(1, membershipId)
            stmt.executeUpdate()
        }
    }

    fun insertGridPrequalification(
        serviceProvidingGroupId: Long,
        impactedSystemOperatorId: Long,
        status: ServiceProvidingGroupGridPrequalificationStatus =
            ServiceProvidingGroupGridPrequalificationStatus.REQUESTED,
    ): Long =
        queryLong(
            "INSERT INTO flex.service_providing_group_grid_prequalification " +
                "(service_providing_group_id, impacted_system_operator_id, status) VALUES (?, ?, ?) RETURNING id",
            serviceProvidingGroupId,
            impactedSystemOperatorId,
            status.value,
        )

    /**
     * A grid prequalification that is approved, which a suspension of the group by the impacted system operator needs.
     * It is inserted as requested and then approved, as the status of a new grid prequalification must be requested.
     */
    fun insertApprovedGridPrequalification(
        serviceProvidingGroupId: Long,
        impactedSystemOperatorId: Long,
        prequalifiedAt: Instant = Instant.parse("2024-01-01T08:00:00Z"),
    ): Long {
        val id = insertGridPrequalification(serviceProvidingGroupId, impactedSystemOperatorId)
        conn.prepareStatement(
            "UPDATE flex.service_providing_group_grid_prequalification SET status = 'approved', prequalified_at = ? WHERE id = ?",
        ).use { stmt ->
            stmt.setObject(1, prequalifiedAt.atOffset(ZoneOffset.UTC))
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
        return id
    }

    /** Approves the grid prequalification with `prequalified_at` set to the time of the transaction. */
    fun approveGridPrequalification(id: Long) {
        conn.prepareStatement(
            "UPDATE flex.service_providing_group_grid_prequalification " +
                "SET status = 'approved', prequalified_at = current_timestamp WHERE id = ?",
        ).use { stmt ->
            stmt.setLong(1, id)
            stmt.executeUpdate()
        }
    }

    /** A suspension of the group by the impacted system operator, which needs an approved grid prequalification of both. */
    fun insertGridSuspension(serviceProvidingGroupId: Long, impactedSystemOperatorId: Long, reason: String = "other"): Long =
        queryLong(
            "INSERT INTO flex.service_providing_group_grid_suspension (service_providing_group_id, impacted_system_operator_id, reason) " +
                "VALUES (?, ?, ?) RETURNING id",
            serviceProvidingGroupId,
            impactedSystemOperatorId,
            reason,
        )

    /** Deletes the suspension, which moves it to the history. */
    fun deleteGridSuspension(id: Long) {
        conn.prepareStatement("DELETE FROM flex.service_providing_group_grid_suspension WHERE id = ?").use { stmt ->
            stmt.setLong(1, id)
            stmt.executeUpdate()
        }
    }

    /**
     * Changes the reason of the suspension, which archives the previous revision in the history. A revision is only
     * archived when the change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun changeGridSuspensionReason(id: Long, reason: String) {
        conn.prepareStatement("UPDATE flex.service_providing_group_grid_suspension SET reason = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, reason)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /**
     * Changes the status of the grid prequalification, which archives the previous revision in the history. A revision
     * is only archived when the change is made in another transaction than the insert, so call this in a [seed] block
     * of its own.
     */
    fun changeGridPrequalificationStatus(id: Long, status: ServiceProvidingGroupGridPrequalificationStatus) {
        conn.prepareStatement("UPDATE flex.service_providing_group_grid_prequalification SET status = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, status.value)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /**
     * Runs the job that keeps the grid prequalifications in line with the product applications and memberships of the
     * groups. The database runs it every hour, and when a product application changes. Call it in a [seed] block of its
     * own, after the data it reads is in place.
     */
    fun syncGridPrequalifications() {
        conn.createStatement().use { it.execute("SELECT flex.service_providing_group_grid_prequalification_sync()") }
    }

    fun insertMeteringGridArea(name: String = "Test MGA", businessId: String = uniqueEicY()): Long =
        queryLong(
            "INSERT INTO flex.metering_grid_area (business_id, name) VALUES (?, ?) RETURNING id",
            businessId,
            name,
        )

    /** Puts the accounting point in the metering grid area. A null [validTo] means no end. */
    fun insertAccountingPointMeteringGridArea(
        accountingPointId: Long,
        meteringGridAreaId: Long,
        validFrom: Instant = osloMidnight("2024-01-01"),
        validTo: Instant? = null,
    ): Long =
        queryLong(
            "INSERT INTO flex.accounting_point_metering_grid_area " +
                "(accounting_point_id, metering_grid_area_id, valid_time_range) " +
                "VALUES (?, ?, tstzrange(?::timestamptz, ?::timestamptz, '[)')) RETURNING id",
            accountingPointId,
            meteringGridAreaId,
            validFrom.atOffset(ZoneOffset.UTC),
            validTo?.atOffset(ZoneOffset.UTC),
        )

    /** Makes the system operator the owner of the metering grid area. A null [validTo] means no end. */
    fun insertMeteringGridAreaSystemOperator(
        meteringGridAreaId: Long,
        systemOperatorId: Long,
        validFrom: Instant = osloMidnight("2024-01-01"),
        validTo: Instant? = null,
    ): Long =
        queryLong(
            "INSERT INTO flex.metering_grid_area_system_operator " +
                "(metering_grid_area_id, system_operator_id, valid_time_range) " +
                "VALUES (?, ?, tstzrange(?::timestamptz, ?::timestamptz, '[)')) RETURNING id",
            meteringGridAreaId,
            systemOperatorId,
            validFrom.atOffset(ZoneOffset.UTC),
            validTo?.atOffset(ZoneOffset.UTC),
        )

    /** Inserts a party of [role], owned by a new organisation entity. */
    fun insertParty(role: TestPartyRole, name: String = "Test ${role.abbreviation}"): Long =
        insertParty(insertOrganisationEntity("$name - ENT"), name, role.type, role.role)

    private fun insertTimeline(table: String, columns: String, values: List<Any?>, validFrom: Instant, validTo: Instant?): Long =
        queryLong(
            "INSERT INTO flex.$table ($columns, valid_time_range) " +
                "VALUES (${values.joinToString { "?" }}, tstzrange(?::timestamptz, ?::timestamptz, '[)')) RETURNING id",
            *values.toTypedArray(),
            validFrom.atOffset(ZoneOffset.UTC),
            validTo?.atOffset(ZoneOffset.UTC),
        )

    /** Gives the metering grid area a price area, which is the bidding zone of its accounting points. */
    fun insertMeteringGridAreaPriceArea(
        meteringGridAreaId: Long,
        priceArea: String = "NO3",
        validFrom: Instant = osloMidnight("2023-10-01"),
        validTo: Instant? = null,
    ): Long = insertTimeline(
        "metering_grid_area_price_area",
        "metering_grid_area_id, price_area",
        listOf(meteringGridAreaId, priceArea),
        validFrom,
        validTo,
    )

    fun insertAccountingPointEnergySupplier(
        accountingPointId: Long,
        energySupplierId: Long,
        validFrom: Instant = osloMidnight("2024-01-01"),
        validTo: Instant? = null,
    ): Long = insertTimeline(
        "accounting_point_energy_supplier",
        "accounting_point_id, energy_supplier_id",
        listOf(accountingPointId, energySupplierId),
        validFrom,
        validTo,
    )

    fun insertAccountingPointEndUser(
        accountingPointId: Long,
        endUserId: Long,
        validFrom: Instant = osloMidnight("2024-01-01"),
        validTo: Instant? = null,
    ): Long = insertTimeline(
        "accounting_point_end_user",
        "accounting_point_id, end_user_id",
        listOf(accountingPointId, endUserId),
        validFrom,
        validTo,
    )

    /** The balance responsible party of an energy supplier in a metering grid area. [energyDirection] is production or consumption. */
    @Suppress("LongParameterList")
    fun insertEnergySupplierBalanceResponsibility(
        meteringGridAreaId: Long,
        energySupplierId: Long,
        balanceResponsiblePartyId: Long,
        energyDirection: String = "production",
        validFrom: Instant = osloMidnight("2024-01-01"),
        validTo: Instant? = null,
    ): Long = insertTimeline(
        "energy_supplier_balance_responsibility",
        "metering_grid_area_id, energy_supplier_id, balance_responsible_party_id, energy_direction",
        listOf(meteringGridAreaId, energySupplierId, balanceResponsiblePartyId, energyDirection),
        validFrom,
        validTo,
    )

    /** A contract that makes the service provider the provider of the controllable unit in the given period. */
    @Suppress("LongParameterList")
    fun insertControllableUnitServiceProvider(
        controllableUnitId: Long,
        serviceProviderId: Long,
        endUserId: Long,
        contractReference: String = "Test contract",
        validFrom: Instant = osloMidnight("2024-01-01"),
        validTo: Instant? = null,
    ): Long = insertTimeline(
        "controllable_unit_service_provider",
        "controllable_unit_id, service_provider_id, end_user_id, contract_reference",
        listOf(controllableUnitId, serviceProviderId, endUserId, contractReference),
        validFrom,
        validTo,
    )

    fun insertSystemOperatorProductType(systemOperatorId: Long, productTypeId: Long, status: String = "active"): Long =
        queryLong(
            "INSERT INTO flex.system_operator_product_type (system_operator_id, product_type_id, status) " +
                "VALUES (?, ?, ?) RETURNING id",
            systemOperatorId,
            productTypeId,
            status,
        )

    /**
     * Changes the status, which archives the previous revision in the history. A revision is only archived when the
     * change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun updateSystemOperatorProductTypeStatus(id: Long, status: String) {
        conn.prepareStatement("UPDATE flex.system_operator_product_type SET status = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, status)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    fun insertProductType(
        name: String = "Test product type",
        businessId: String = UUID.randomUUID().toString(),
        productGroup: String = businessId,
    ): Long =
        queryLong(
            "INSERT INTO flex.product_type (business_id, name, service, product_group) VALUES (?, ?, 'test', ?) RETURNING id",
            businessId,
            name,
            productGroup,
        )

    /**
     * Note: the trigger that creates grid prequalifications from product applications
     * does not run when seeding with [Triggers.OFF], so this does not make the SO an ISO.
     * The timestamps are what the triggers on the status of the application check, and are not set by default.
     */
    @Suppress("LongParameterList")
    fun insertServiceProvidingGroupProductApplication(
        serviceProvidingGroupId: Long,
        procuringSystemOperatorId: Long,
        productTypeIds: List<Long>,
        status: ServiceProvidingGroupProductApplicationStatus = ServiceProvidingGroupProductApplicationStatus.REQUESTED,
        completeAt: Instant? = null,
        prequalifiedAt: Instant? = null,
        verifiedAt: Instant? = null,
        prequalificationExpiresAt: Instant? = null,
        applicationDetails: String? = null,
    ): Long =
        queryLong(
            "INSERT INTO flex.service_providing_group_product_application " +
                "(service_providing_group_id, procuring_system_operator_id, product_type_ids, status, " +
                "maximum_active_power_up, maximum_active_power_down, complete_at, prequalified_at, verified_at, " +
                "prequalification_expires_at, application_details) " +
                "VALUES (?, ?, ?::bigint[], ?, 1.0, 1.0, ?::timestamptz, ?::timestamptz, ?::timestamptz, ?::timestamptz, ?::jsonb) RETURNING id",
            serviceProvidingGroupId,
            procuringSystemOperatorId,
            conn.createArrayOf("bigint", productTypeIds.toTypedArray()),
            status.value,
            completeAt?.atOffset(ZoneOffset.UTC),
            prequalifiedAt?.atOffset(ZoneOffset.UTC),
            verifiedAt?.atOffset(ZoneOffset.UTC),
            prequalificationExpiresAt?.atOffset(ZoneOffset.UTC),
            applicationDetails,
        )

    /**
     * Changes the additional information of the product application, which archives the previous revision in the
     * history. A revision is only archived when the change is made in another transaction than the insert, so call
     * this in a [seed] block of its own.
     */
    fun changeServiceProvidingGroupProductApplicationInformation(id: Long, additionalInformation: String) {
        conn.prepareStatement("UPDATE flex.service_providing_group_product_application SET additional_information = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, additionalInformation)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /**
     * A suspension of the group for the product types, by the procuring system operator. With [Triggers.ON] the
     * operator must have a product application for the group that is ready for the market, for each product type.
     */
    fun insertServiceProvidingGroupProductSuspension(
        serviceProvidingGroupId: Long,
        procuringSystemOperatorId: Long,
        productTypeIds: List<Long>,
        reason: String = "other",
    ): Long =
        queryLong(
            "INSERT INTO flex.service_providing_group_product_suspension " +
                "(service_providing_group_id, procuring_system_operator_id, product_type_ids, reason) " +
                "VALUES (?, ?, ?::bigint[], ?) RETURNING id",
            serviceProvidingGroupId,
            procuringSystemOperatorId,
            conn.createArrayOf("bigint", productTypeIds.toTypedArray()),
            reason,
        )

    /**
     * Changes the reason of the suspension, which archives the previous revision in the history. A revision is only
     * archived when the change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun changeServiceProvidingGroupProductSuspensionReason(id: Long, reason: String) {
        conn.prepareStatement("UPDATE flex.service_providing_group_product_suspension SET reason = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, reason)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /** Deletes the suspension, which moves it to the history. Seed with [Triggers.ON], so that the audit trigger runs. */
    fun deleteServiceProvidingGroupProductSuspension(id: Long) {
        conn.prepareStatement("DELETE FROM flex.service_providing_group_product_suspension WHERE id = ?").use { stmt ->
            stmt.setLong(1, id)
            stmt.executeUpdate()
        }
    }

    /**
     * An application of the service provider to the system operator for the product types. With [Triggers.ON] the
     * product types must be active for the system operator, and the status must be requested. A qualified application
     * gets a time of qualification.
     */
    fun insertServiceProviderProductApplication(
        serviceProviderId: Long,
        systemOperatorId: Long,
        productTypeIds: List<Long>,
        status: ServiceProviderProductApplicationStatus = ServiceProviderProductApplicationStatus.REQUESTED,
    ): Long =
        queryLong(
            "INSERT INTO flex.service_provider_product_application " +
                "(service_provider_id, system_operator_id, product_type_ids, status, qualified_at) " +
                "VALUES (?, ?, ?::bigint[], ?, CASE WHEN ? = 'qualified' THEN current_timestamp END) RETURNING id",
            serviceProviderId,
            systemOperatorId,
            conn.createArrayOf("bigint", productTypeIds.toTypedArray()),
            status.value,
            status.value,
        )

    /**
     * Changes the status of the application, which archives the previous revision in the history. A revision is only
     * archived when the change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun changeServiceProviderProductApplicationStatus(id: Long, status: ServiceProviderProductApplicationStatus) {
        conn.prepareStatement("UPDATE flex.service_provider_product_application SET status = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, status.value)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /** Qualifies the application, with the time of the qualification that the status needs. */
    fun qualifyServiceProviderProductApplication(id: Long) {
        conn.prepareStatement(
            "UPDATE flex.service_provider_product_application SET status = 'qualified', qualified_at = current_timestamp WHERE id = ?",
        ).use { stmt ->
            stmt.setLong(1, id)
            stmt.executeUpdate()
        }
    }

    /**
     * A suspension of the service provider for the product types, by the procuring system operator. With [Triggers.ON]
     * the operator must have qualified the service provider for each product type.
     */
    fun insertServiceProviderProductSuspension(
        serviceProviderId: Long,
        procuringSystemOperatorId: Long,
        productTypeIds: List<Long>,
        reason: String = "other",
    ): Long =
        queryLong(
            "INSERT INTO flex.service_provider_product_suspension " +
                "(service_provider_id, procuring_system_operator_id, product_type_ids, reason) " +
                "VALUES (?, ?, ?::bigint[], ?) RETURNING id",
            serviceProviderId,
            procuringSystemOperatorId,
            conn.createArrayOf("bigint", productTypeIds.toTypedArray()),
            reason,
        )

    /**
     * Changes the reason of the suspension, which archives the previous revision in the history. A revision is only
     * archived when the change is made in another transaction than the insert, so call this in a [seed] block of its own.
     */
    fun changeServiceProviderProductSuspensionReason(id: Long, reason: String) {
        conn.prepareStatement("UPDATE flex.service_provider_product_suspension SET reason = ? WHERE id = ?").use { stmt ->
            stmt.setString(1, reason)
            stmt.setLong(2, id)
            stmt.executeUpdate()
        }
    }

    /** Deletes the suspension, which moves it to the history. Seed with [Triggers.ON], so that the audit trigger runs. */
    fun deleteServiceProviderProductSuspension(id: Long) {
        conn.prepareStatement("DELETE FROM flex.service_provider_product_suspension WHERE id = ?").use { stmt ->
            stmt.setLong(1, id)
            stmt.executeUpdate()
        }
    }

    /** Inserts a person entity. Uses [businessId] as the name suffix so entities are easy to tell apart. */
    fun insertPerson(businessId: String, businessIdType: String = "email", name: String = "Person $businessId"): Long =
        queryLong(
            "INSERT INTO flex.entity (name, type, business_id, business_id_type) " +
                "VALUES (?, 'person', ?, ?) RETURNING id",
            name,
            businessId,
            businessIdType,
        )

    /** Inserts an end user party owned by a fresh person entity. */
    fun insertEndUserParty(
        status: String = "active",
        ownerEmail: String = "owner-${UUID.randomUUID()}@example.com",
    ): Long =
        queryLong(
            "INSERT INTO flex.party (entity_id, name, type, role, status) " +
                "VALUES (?, ?, 'end_user', 'flex_end_user', ?) RETURNING id",
            insertPerson(ownerEmail),
            "Party $ownerEmail",
            status,
        )

    fun insertPartyMembership(partyId: Long, entityId: Long, scopes: List<String> = listOf("manage:auth")): Long =
        queryLong(
            "INSERT INTO flex.party_membership (party_id, entity_id, scopes) " +
                "VALUES (?, ?, ?::flex.scope[]) RETURNING id",
            partyId,
            entityId,
            scopes.joinToString(",", "{", "}"),
        )

    /** Gives the party to another entity, so that the former owner can no longer assume it (unless it is a member). */
    fun changePartyOwner(partyId: Long, newOwnerEntityId: Long) {
        conn.prepareStatement("UPDATE flex.party SET entity_id = ? WHERE id = ?").use { stmt ->
            stmt.setLong(1, newOwnerEntityId)
            stmt.setLong(2, partyId)
            stmt.executeUpdate()
        }
    }

    /** Removes the membership, so that the entity can no longer assume the party (unless it owns it). */
    fun deletePartyMembership(membershipId: Long) {
        conn.prepareStatement("DELETE FROM flex.party_membership WHERE id = ?").use { stmt ->
            stmt.setLong(1, membershipId)
            stmt.executeUpdate()
        }
    }

    /**
     * Creates a person entity with the given business id and makes it a member of [partyId], with email
     * notifications turned off for the party if [emailNotificationsEnabled] is false.
     */
    fun insertPartyMember(
        partyId: Long,
        businessId: String,
        businessIdType: String = "email",
        name: String = "Person $businessId",
        emailNotificationsEnabled: Boolean = true,
    ) {
        val membership = insertPartyMembership(partyId, insertPerson(businessId, businessIdType, name))
        if (!emailNotificationsEnabled) setEmailNotificationsEnabled(membership, false)
    }

    /**
     * Sets the email notification setting of a membership. The setting is created together with the membership
     * by a trigger, so it is inserted here when the seed runs with triggers off.
     */
    fun setEmailNotificationsEnabled(membershipId: Long, enabled: Boolean) {
        execute(
            "INSERT INTO flex.party_membership_setting (party_membership_id, email_notifications_enabled) " +
                "VALUES (?, ?) ON CONFLICT (party_membership_id) DO UPDATE " +
                "SET email_notifications_enabled = EXCLUDED.email_notifications_enabled",
            membershipId,
            enabled,
        )
    }

    fun insertNotice(partyId: Long, status: String, key: String = UUID.randomUUID().toString()): Long =
        queryLong(
            "INSERT INTO flex.notice (party_id, type, status, deduplication_key) " +
                "VALUES (?, 'no.elhub.flex.test'::ltree, ?, ?) RETURNING id",
            partyId,
            status,
            key,
        )

    private fun queryString(sql: String, vararg params: Any?): String =
        conn.prepareStatement(sql).use { stmt ->
            params.forEachIndexed { i, p -> stmt.setObject(i + 1, p) }
            stmt.executeQuery().use { rs ->
                rs.next()
                rs.getString(1)
            }
        }

    /** Executes an arbitrary update statement with positional parameters. */
    fun execute(sql: String, vararg params: Any?) {
        conn.prepareStatement(sql).use { stmt ->
            params.forEachIndexed { i, p -> stmt.setObject(i + 1, p) }
            stmt.executeUpdate()
        }
    }

    /** Returns the ID of the identity with the given `eid`. */
    fun identityId(eid: String): Long = queryLong("SELECT id FROM flex.identity WHERE eid::text = ?", eid)

    private fun queryLong(sql: String, vararg params: Any?): Long =
        conn.prepareStatement(sql).use { stmt ->
            params.forEachIndexed { i, p -> stmt.setObject(i + 1, p) }
            stmt.executeQuery().use { rs ->
                rs.next()
                rs.getLong(1)
            }
        }
}
