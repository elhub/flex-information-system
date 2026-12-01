package no.elhub.flex.jobs.eventworker.notification

import no.elhub.flex.jobs.eventworker.consumer.Event

/**
 * The queries that give the recipients of the notification of an event.
 * Each query returns one `bigint`party ID per row.
 */
@Suppress("LargeClass")
internal object RecipientQueries {

    val systemOperatorProductTypeCreate = """
        SELECT system_operator_id
        FROM api.system_operator_product_type sopt
        WHERE sopt.id = :resource_id
        UNION
        SELECT party_id FROM api.party_history
        WHERE type = 'service_provider'
        AND status = 'active'
        AND tstzrange(recorded_at, replaced_at, '[)') @> :recorded_at::timestamptz
        """

    val systemOperatorProductTypeUpdate = """
        SELECT system_operator_id
        FROM api.system_operator_product_type sopt
        WHERE sopt.id = :resource_id
        """

    val serviceProvidingGroupProductApplication = """
        SELECT spgpa.procuring_system_operator_id
        FROM api.service_providing_group_product_application spgpa
        WHERE spgpa.id = :resource_id
        UNION
        SELECT spg.service_provider_id
        FROM api.service_providing_group spg
        WHERE spg.id = (
            SELECT service_providing_group_id
            FROM api.service_providing_group_product_application spgpa
            WHERE spgpa.id = :resource_id
        )
        """

    val serviceProvidingGroupProductApplicationComment = """
        SELECT DISTINCT
            unnest(ARRAY[spg.service_provider_id, spgpa.procuring_system_operator_id])::bigint
        -- using SPGPA comment history because visibility can change over time
        FROM api.service_providing_group_product_application_comment_history AS spgpach
            -- not using SPGPA history because the resource cannot be deleted
            INNER JOIN api.service_providing_group_product_application AS spgpa
                ON spgpach.service_providing_group_product_application_id = spgpa.id
            -- SPG cannot be deleted + SP does not change
            INNER JOIN api.service_providing_group AS spg
                ON spgpa.service_providing_group_id = spg.id
        WHERE spgpach.service_providing_group_product_application_comment_id = :resource_id
            AND tstzrange(spgpach.recorded_at, spgpach.replaced_at, '[]')
                @> :recorded_at::timestamptz
            -- private comments do not lead to notifications
            AND spgpach.visibility = 'any_involved_party'
        """

    val serviceProvidingGroupProductApplicationAttachment = """
        SELECT spgpa.procuring_system_operator_id
        FROM api.service_providing_group_product_application spgpa
        WHERE spgpa.id = :source_id
        UNION
        SELECT spg.service_provider_id
        FROM api.service_providing_group_product_application spgpa
            INNER JOIN api.service_providing_group spg
                ON spgpa.service_providing_group_id = spg.id
        WHERE spgpa.id = :source_id
        """

    val controllableUnitCreate = """
        SELECT unnest(
            array_remove(
                array[cuso.system_operator_id, cueu.end_user_id], null
            )
        )::bigint
        FROM notification.controllable_unit_system_operator AS cuso
            LEFT JOIN notification.controllable_unit_end_user AS cueu
                ON cuso.controllable_unit_id = cueu.controllable_unit_id
                    AND cueu.valid_time_range @> :recorded_at::timestamptz
        WHERE cuso.controllable_unit_id = :resource_id
            AND cuso.valid_time_range @> :recorded_at::timestamptz
        """

    val controllableUnitUpdate = """
        SELECT ap.system_operator_id
        FROM api.controllable_unit AS cu
        INNER JOIN api.accounting_point AS ap
        ON cu.accounting_point_id = ap.id
        WHERE cu.id = :resource_id
        AND cu.status != 'new'
        UNION
        SELECT service_provider_id
        FROM api.controllable_unit_service_provider_history cusph
        WHERE cusph.controllable_unit_id = :resource_id
        AND tstzrange(cusph.recorded_at, cusph.replaced_at, '[)') @> :recorded_at::timestamptz
        AND cusph.valid_from IS NOT NULL
        AND tstzrange(cusph.valid_from, cusph.valid_to, '[)') @> :recorded_at::timestamptz
        """

    // using history on CU-SP because EU depends on valid time
    //   the subquery allows us to get only the 2 latest versions of CU-SP at the
    //   time of the event (i.e., both versions before and after the update)
    // just checking the start of the CU-SP valid time because functionally
    //   speaking, this valid time should actually be aligned with the end user
    //   valid time, so it is a way to avoid notifying people that are not really
    //   concerned when we just correct a mistake
    val controllableUnitServiceProviderUpdateDelete = """
        SELECT DISTINCT unnest(
            array_remove(
                array[
                    cusph.service_provider_id,
                    cuso.system_operator_id,
                    cueu.end_user_id
                ],
                null
            )
        )::bigint
        FROM (
            SELECT
                cusph.service_provider_id,
                cusph.controllable_unit_id,
                cusph.valid_from
            FROM api.controllable_unit_service_provider_history AS cusph
            WHERE cusph.controllable_unit_service_provider_id = :resource_id
            AND cusph.recorded_at <= :recorded_at
            ORDER BY cusph.recorded_at DESC LIMIT 2
        ) AS cusph
            INNER JOIN notification.controllable_unit_system_operator AS cuso
                ON cusph.controllable_unit_id = cuso.controllable_unit_id
                    AND cuso.valid_time_range @> cusph.valid_from
            LEFT JOIN notification.controllable_unit_end_user AS cueu
                ON cusph.controllable_unit_id = cueu.controllable_unit_id
                    AND cueu.valid_time_range @> cusph.valid_from
        """

    // not using history on CU-SP for CU ID and SP ID because they are stable
    // valid time check: notifying all end users that (up to the latest knowledge)
    //   are in charge of the AP during at least a part of the CU-SP validity period
    val controllableUnitServiceProviderCreate = """
        SELECT unnest(
            array_remove(
                array[
                    cusp.service_provider_id,
                    cuso.system_operator_id,
                    cueu.end_user_id
                ],
                null
            )
        )::bigint
        FROM api.controllable_unit_service_provider AS cusp
            INNER JOIN notification.controllable_unit_system_operator AS cuso
                ON cusp.controllable_unit_id = cuso.controllable_unit_id
                    AND cuso.valid_time_range
                    && tstzrange(cusp.valid_from, cusp.valid_to, '[)')
            LEFT JOIN notification.controllable_unit_end_user AS cueu
                ON cusp.controllable_unit_id = cueu.controllable_unit_id
                    AND cueu.valid_time_range
                    && tstzrange(cusp.valid_from, cusp.valid_to, '[)')
        WHERE cusp.id = :resource_id
            AND tstzrange(cusp.valid_from, cusp.valid_to, '[)')
            @> :recorded_at::timestamptz
        """

    val serviceProviderProductApplication = """
        SELECT unnest(array[system_operator_id, service_provider_id])::bigint
        FROM api.service_provider_product_application_history
        WHERE service_provider_product_application_id = :resource_id
        AND tstzrange(recorded_at, replaced_at, '[)') @> :recorded_at::timestamptz
        """

    // using inclusive end record time here because SPPS is a deletable resource
    // (in order to notify delete events, we need to catch the last version in the
    // history, which ends right at the event timestamp, so its record time does
    // NOT contain it, so we do not catch it if we filter with exclusive end)
    val serviceProviderProductSuspension = """
        SELECT DISTINCT sppsh.service_provider_id::bigint
        FROM api.service_provider_product_suspension_history AS sppsh
        WHERE sppsh.service_provider_product_suspension_id = :resource_id
            AND tstzrange(sppsh.recorded_at, sppsh.replaced_at, '[]') @> :recorded_at::timestamptz
        UNION ALL
        SELECT DISTINCT sppah.system_operator_id::bigint
        FROM api.service_provider_product_suspension_history AS sppsh
            INNER JOIN api.service_provider_product_application_history AS sppah
                ON sppsh.service_provider_id = sppah.service_provider_id
                    AND sppsh.product_type_ids && sppah.product_type_ids
                    AND tstzrange(sppah.recorded_at, sppah.replaced_at, '[)')
                        @> :recorded_at::timestamptz
        WHERE sppsh.service_provider_product_suspension_id = :resource_id
            AND tstzrange(sppsh.recorded_at, sppsh.replaced_at, '[]')
                @> :recorded_at::timestamptz
        """

    val serviceProviderProductSuspensionComment = """
        SELECT DISTINCT
            unnest(
                ARRAY[sppsh.service_provider_id, sppsh.procuring_system_operator_id]
            )::bigint
        -- using history because comments can be deleted
        FROM api.service_provider_product_suspension_comment_history AS sppsch
            -- using history because suspensions can be deleted
            INNER JOIN api.service_provider_product_suspension_history AS sppsh
                ON sppsch.service_provider_product_suspension_id
                    = sppsh.service_provider_product_suspension_id
                    AND tstzrange(sppsh.recorded_at, sppsh.replaced_at, '[]')
                        @> :recorded_at::timestamptz
        WHERE sppsch.service_provider_product_suspension_comment_id = :resource_id
            AND tstzrange(sppsch.recorded_at, sppsch.replaced_at, '[]')
                @> :recorded_at::timestamptz
            -- private comments do not lead to notifications
            AND sppsch.visibility = 'any_involved_party'
        """

    val serviceProvidingGroupCreate = """
        SELECT service_provider_id
        FROM api.service_providing_group spg
        WHERE spg.id = :resource_id
        """

    val serviceProvidingGroupUpdate = """
        SELECT service_provider_id
        FROM api.service_providing_group spg
        WHERE spg.id = :resource_id
        UNION
        SELECT cuso.system_operator_id
        FROM notification.controllable_unit_system_operator AS cuso
        WHERE cuso.controllable_unit_id IN (
                SELECT controllable_unit_id
                FROM api.service_providing_group_membership_history spgmh
                    INNER JOIN api.service_providing_group_history spgh
                        ON spgh.service_providing_group_id
                            = spgmh.service_providing_group_id
                WHERE spgh.service_providing_group_id = :resource_id
                    AND spgh.status != 'new'
                    AND tstzrange(spgh.recorded_at, spgh.replaced_at, '[)')
                        @> :recorded_at::timestamptz
                    AND tstzrange(spgmh.recorded_at, spgmh.replaced_at, '[)')
                        @> :recorded_at::timestamptz
            )
            AND cuso.valid_time_range @> :recorded_at::timestamptz
        """

    val serviceProvidingGroupMembership = """
        SELECT service_provider_id
        FROM api.service_providing_group spg
        WHERE spg.id = (
            SELECT DISTINCT service_providing_group_id
            FROM api.service_providing_group_membership_history spgmh
            WHERE spgmh.service_providing_group_membership_id = :resource_id
            AND tstzrange(spgmh.recorded_at, spgmh.replaced_at, '[]') @> :recorded_at::timestamptz
        )
        UNION
        SELECT impacted_system_operator_id
        FROM api.service_providing_group_grid_prequalification spggp
        WHERE spggp.service_providing_group_id = (
            SELECT DISTINCT service_providing_group_id
            FROM api.service_providing_group_membership_history spgmh
            WHERE spgmh.service_providing_group_membership_id = :resource_id
            AND tstzrange(spgmh.recorded_at, spgmh.replaced_at, '[]') @> :recorded_at::timestamptz
        )
        """

    val serviceProvidingGroupGridPrequalification = """
        SELECT impacted_system_operator_id
        FROM api.service_providing_group_grid_prequalification spggp
        WHERE spggp.id = :resource_id
        UNION
        SELECT service_provider_id
        FROM api.service_providing_group spg
        WHERE spg.id = (
            SELECT service_providing_group_id
            FROM api.service_providing_group_grid_prequalification spggp
            WHERE spggp.id = :resource_id
        )
        """

    val serviceProvidingGroupGridPrequalificationComment = """
        SELECT DISTINCT
            unnest(ARRAY[spg.service_provider_id, spggp.impacted_system_operator_id])::bigint
        -- using SPGGP comment history because visibility can change over time
        FROM api.service_providing_group_grid_prequalification_comment_history AS spggpch
            -- not using SPGGP history because the resource cannot be deleted
            INNER JOIN api.service_providing_group_grid_prequalification AS spggp
                ON spggpch.service_providing_group_grid_prequalification_id = spggp.id
            -- SPG cannot be deleted + SP does not change
            INNER JOIN api.service_providing_group AS spg
                ON spggp.service_providing_group_id = spg.id
        WHERE spggpch.service_providing_group_grid_prequalification_comment_id = :resource_id
            AND tstzrange(spggpch.recorded_at, spggpch.replaced_at, '[]')
                @> :recorded_at::timestamptz
            -- private comments do not lead to notifications
            AND spggpch.visibility = 'any_involved_party'
        """

    val technicalResource = """
        SELECT service_provider_id
        FROM api.controllable_unit_service_provider_history cusph
        WHERE cusph.controllable_unit_id = (
            SELECT controllable_unit_id
            FROM api.technical_resource_history trh
            WHERE trh.technical_resource_id = :resource_id
            LIMIT 1
        )
        AND tstzrange(cusph.recorded_at, cusph.replaced_at, '[)') @> :recorded_at::timestamptz
        AND cusph.valid_from IS NOT NULL
        AND tstzrange(cusph.valid_from, cusph.valid_to, '[)') @> :recorded_at::timestamptz
        UNION
        SELECT cuso.system_operator_id
        FROM api.controllable_unit AS cu
            INNER JOIN notification.controllable_unit_system_operator AS cuso
                ON cu.id = cuso.controllable_unit_id
        WHERE cu.id = (
                SELECT controllable_unit_id
                FROM api.technical_resource_history trh
                WHERE trh.technical_resource_id = :resource_id
                LIMIT 1
            )
            AND cu.status != 'new'
            AND cuso.valid_time_range @> :recorded_at::timestamptz
        """

    val serviceProviderProductApplicationComment = """
        SELECT DISTINCT
            unnest(ARRAY[sppa.service_provider_id, sppa.system_operator_id])::bigint
        -- using SPPA comment history because visibility can change over time
        FROM api.service_provider_product_application_comment_history AS sppach
            -- not using SPPA history because the resource cannot be deleted
            INNER JOIN api.service_provider_product_application AS sppa
                ON sppach.service_provider_product_application_id = sppa.id
        WHERE sppach.service_provider_product_application_comment_id = :resource_id
            AND tstzrange(sppach.recorded_at, sppach.replaced_at, '[]')
                @> :recorded_at::timestamptz
            -- private comments do not lead to notifications
            AND sppach.visibility = 'any_involved_party'
        """

    val controllableUnitLookupCU = """
        SELECT cueu.end_user_id
        FROM notification.controllable_unit_end_user AS cueu
        WHERE cueu.controllable_unit_id = :cu_id
            AND cueu.valid_time_range @> :recorded_at::timestamptz
        """

    val controllableUnitLookupAP = """
        SELECT apeu.end_user_id
        FROM notification.accounting_point_end_user AS apeu
        WHERE apeu.accounting_point_id = :ap_id
            AND apeu.valid_time_range @> :recorded_at::timestamptz
        """

    val serviceProvidingGroupGridSuspension = """
        -- SP
        SELECT spg.service_provider_id
        FROM api.service_providing_group_grid_suspension_history AS spggsh
            INNER JOIN api.service_providing_group AS spg
                ON spggsh.service_providing_group_id = spg.id
            -- SPG cannot be deleted + SP does not change
        WHERE spggsh.service_providing_group_grid_suspension_id = :resource_id
            AND tstzrange(spggsh.recorded_at, spggsh.replaced_at, '[]')
                @> :recorded_at::timestamptz
        -- ISO
        UNION ALL
        SELECT spggph.impacted_system_operator_id
        FROM api.service_providing_group_grid_suspension_history AS spggsh
            INNER JOIN api.service_providing_group_grid_prequalification_history AS spggph
                ON spggsh.service_providing_group_id = spggph.service_providing_group_id
        WHERE spggsh.service_providing_group_grid_suspension_id = :resource_id
            AND tstzrange(spggsh.recorded_at, spggsh.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND tstzrange(spggph.recorded_at, spggph.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND notification.spg_grid_prequalification_ready_for_market_check(spggph)
        -- PSO
        UNION ALL
        SELECT spgpah.procuring_system_operator_id
        FROM api.service_providing_group_grid_suspension_history AS spggsh
            INNER JOIN api.service_providing_group_product_application_history AS spgpah
                ON spggsh.service_providing_group_id = spgpah.service_providing_group_id
        WHERE spggsh.service_providing_group_grid_suspension_id = :resource_id
            AND tstzrange(spggsh.recorded_at, spggsh.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND tstzrange(spgpah.recorded_at, spgpah.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND notification.spg_product_application_ready_for_market_check(spgpah)
        """

    val serviceProvidingGroupGridSuspensionComment = """
        SELECT DISTINCT
            unnest(ARRAY[
                spg.service_provider_id,
                spggsh.impacted_system_operator_id
            ])::bigint
        -- using SPGGS(C) history because of visibility + possible deletion
        FROM api.service_providing_group_grid_suspension_comment_history AS spggsch
            INNER JOIN api.service_providing_group_grid_suspension_history AS spggsh
                ON spggsch.service_providing_group_grid_suspension_id
                    = spggsh.service_providing_group_grid_suspension_id
            -- SPG cannot be deleted + SP does not change
            INNER JOIN api.service_providing_group AS spg
                ON spggsh.service_providing_group_id = spg.id
        WHERE spggsch.service_providing_group_grid_suspension_comment_id = :resource_id
            AND tstzrange(spggsch.recorded_at, spggsch.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND tstzrange(spggsh.recorded_at, spggsh.replaced_at, '[]')
                @> :recorded_at::timestamptz
            -- private comments do not lead to notifications
            AND spggsch.visibility = 'any_involved_party'
        """

    val serviceProvidingGroupProductSuspension = """
        -- SP
        SELECT spg.service_provider_id
        FROM api.service_providing_group_product_suspension_history AS spgpsh
            INNER JOIN api.service_providing_group AS spg
                ON spgpsh.service_providing_group_id = spg.id
            -- SPG cannot be deleted + SP does not change
        WHERE spgpsh.service_providing_group_product_suspension_id = :resource_id
            AND tstzrange(spgpsh.recorded_at, spgpsh.replaced_at, '[]')
                @> :recorded_at::timestamptz
        -- PSO
        UNION ALL
        SELECT spgpah.procuring_system_operator_id
        FROM api.service_providing_group_product_suspension_history AS spgpsh
            INNER JOIN api.service_providing_group_product_application_history AS spgpah
                ON spgpsh.service_providing_group_id = spgpah.service_providing_group_id
        WHERE spgpsh.service_providing_group_product_suspension_id = :resource_id
            AND tstzrange(spgpsh.recorded_at, spgpsh.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND tstzrange(spgpah.recorded_at, spgpah.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND notification.spg_product_application_ready_for_market_check(spgpah)
        """

    val serviceProvidingGroupProductSuspensionComment = """
        SELECT DISTINCT
            unnest(ARRAY[
                spg.service_provider_id,
                spgpsh.procuring_system_operator_id
            ])::bigint
        -- using SPGPS(C) history because of visibility + possible deletion
        FROM api.service_providing_group_product_suspension_comment_history AS spgpsch
            INNER JOIN api.service_providing_group_product_suspension_history AS spgpsh
                ON spgpsch.service_providing_group_product_suspension_id
                    = spgpsh.service_providing_group_product_suspension_id
            -- SPG cannot be deleted + SP does not change
            INNER JOIN api.service_providing_group AS spg
                ON spgpsh.service_providing_group_id = spg.id
        WHERE spgpsch.service_providing_group_product_suspension_comment_id = :resource_id
            AND tstzrange(spgpsch.recorded_at, spgpsch.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND tstzrange(spgpsh.recorded_at, spgpsh.replaced_at, '[]')
                @> :recorded_at::timestamptz
            -- private comments do not lead to notifications
            AND spgpsch.visibility = 'any_involved_party'
        """

    val controllableUnitSuspension = """
        -- SP
        SELECT cusp.service_provider_id
        FROM api.controllable_unit_suspension_history AS cush
            INNER JOIN api.controllable_unit_service_provider AS cusp
                ON cush.controllable_unit_id = cusp.controllable_unit_id
        WHERE cush.controllable_unit_suspension_id = :resource_id
            AND tstzrange(cush.recorded_at, cush.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND tstzrange(cusp.valid_from, cusp.valid_to, '[)')
                @> :recorded_at::timestamptz
        -- ISO (= CSO)
        UNION
        SELECT cuso.system_operator_id
        FROM api.controllable_unit_suspension_history AS cush
            INNER JOIN notification.controllable_unit_system_operator AS cuso
                ON cush.controllable_unit_id = cuso.controllable_unit_id
        WHERE cush.controllable_unit_suspension_id = :resource_id
            AND tstzrange(cush.recorded_at, cush.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND cuso.valid_time_range @> :recorded_at::timestamptz
        -- PSO
        UNION
        SELECT spgpa.procuring_system_operator_id
        FROM api.controllable_unit_suspension_history AS cush
            INNER JOIN api.service_providing_group_membership AS spgm
                ON cush.controllable_unit_id = spgm.controllable_unit_id
            INNER JOIN api.service_providing_group_product_application AS spgpa
                ON spgm.service_providing_group_id = spgpa.service_providing_group_id
        WHERE cush.controllable_unit_suspension_id = :resource_id
            AND tstzrange(cush.recorded_at, cush.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND tstzrange(spgm.valid_from, spgm.valid_to, '[)')
                @> :recorded_at::timestamptz
            AND notification.spg_product_application_ready_for_market_check(spgpa)
        """

    val controllableUnitSuspensionComment = """
        SELECT DISTINCT
            unnest(ARRAY[
                cusp.service_provider_id,
                cush.impacted_system_operator_id
            ])::bigint
        -- using CUS(C) history because of visibility + possible deletion
        FROM api.controllable_unit_suspension_comment_history AS cusch
            INNER JOIN api.controllable_unit_suspension_history AS cush
                ON cusch.controllable_unit_suspension_id
                    = cush.controllable_unit_suspension_id
            INNER JOIN api.controllable_unit_service_provider AS cusp
                ON cush.controllable_unit_id = cusp.controllable_unit_id
        WHERE cusch.controllable_unit_suspension_comment_id = :resource_id
            AND tstzrange(cusch.recorded_at, cusch.replaced_at, '[]')
                @> :recorded_at::timestamptz
            AND tstzrange(cush.recorded_at, cush.replaced_at, '[)')
                @> :recorded_at::timestamptz
            AND tstzrange(cusp.valid_from, cusp.valid_to, '[)')
                @> :recorded_at::timestamptz
            -- private comments do not lead to notifications
            AND cusch.visibility = 'any_involved_party'
        """

    val accountingPointGridLocation = """
        -- CSO: current SO for the AP at event time
        SELECT ap_so.system_operator_id
        FROM notification.accounting_point_system_operator AS ap_so
            INNER JOIN api.accounting_point_grid_location AS apgl
                ON apgl.accounting_point_id = ap_so.accounting_point_id
        WHERE apgl.id = :resource_id
            AND ap_so.valid_time_range @> :recorded_at::timestamptz
        UNION
        -- PSO: procuring SO with a ready-for-market SPG product application
        -- for a CU behind this AP
        SELECT spgpa.procuring_system_operator_id
        FROM api.accounting_point_grid_location AS apgl
            INNER JOIN api.controllable_unit AS cu
                ON cu.accounting_point_id = apgl.accounting_point_id
            INNER JOIN api.service_providing_group_membership AS spgm
                ON spgm.controllable_unit_id = cu.id
                    AND spgm.valid_from <= :recorded_at::timestamptz
                    AND (spgm.valid_to IS NULL OR spgm.valid_to > :recorded_at::timestamptz)
            INNER JOIN api.service_providing_group_product_application AS spgpa
                ON spgpa.service_providing_group_id = spgm.service_providing_group_id
        WHERE apgl.id = :resource_id
            AND notification.spg_product_application_ready_for_market_check(spgpa)
        """

    private const val EVENT_PREFIX = "no.elhub.flex."

    private fun types(resource: String, vararg actions: String): List<String> =
        actions.map { "$EVENT_PREFIX$resource.$it" }

    private val CREATE_UPDATE = arrayOf("create", "update")
    private val CREATE_UPDATE_DELETE = arrayOf("create", "update", "delete")

    private val queriesByType: Map<String, String> = buildMap {
        fun register(sql: String, resource: String, vararg actions: String) {
            types(resource, *actions).forEach { put(it, sql) }
        }

        register(controllableUnitCreate, "controllable_unit", "create")
        register(controllableUnitUpdate, "controllable_unit", "update")
        register(controllableUnitSuspension, "controllable_unit_suspension", *CREATE_UPDATE_DELETE)
        register(controllableUnitSuspensionComment, "controllable_unit_suspension_comment", *CREATE_UPDATE)
        register(controllableUnitServiceProviderCreate, "controllable_unit_service_provider", "create")
        register(controllableUnitServiceProviderUpdateDelete, "controllable_unit_service_provider", "update", "delete")
        register(systemOperatorProductTypeCreate, "system_operator_product_type", "create")
        register(systemOperatorProductTypeUpdate, "system_operator_product_type", "update")
        register(serviceProviderProductApplication, "service_provider_product_application", *CREATE_UPDATE)
        register(serviceProviderProductApplicationComment, "service_provider_product_application_comment", *CREATE_UPDATE)
        register(serviceProviderProductSuspension, "service_provider_product_suspension", *CREATE_UPDATE_DELETE)
        register(serviceProviderProductSuspensionComment, "service_provider_product_suspension_comment", *CREATE_UPDATE)
        register(serviceProvidingGroupCreate, "service_providing_group", "create")
        register(serviceProvidingGroupUpdate, "service_providing_group", "update")
        register(serviceProvidingGroupMembership, "service_providing_group_membership", *CREATE_UPDATE_DELETE)
        register(serviceProvidingGroupProductApplication, "service_providing_group_product_application", *CREATE_UPDATE)
        register(
            serviceProvidingGroupProductApplicationComment,
            "service_providing_group_product_application_comment",
            *CREATE_UPDATE,
        )
        register(
            serviceProvidingGroupProductApplicationAttachment,
            "service_providing_group_product_application_attachment",
            "create",
            "delete",
        )
        register(
            serviceProvidingGroupGridPrequalification,
            "service_providing_group_grid_prequalification",
            *CREATE_UPDATE
        )
        register(
            serviceProvidingGroupGridPrequalificationComment,
            "service_providing_group_grid_prequalification_comment",
            *CREATE_UPDATE,
        )
        register(serviceProvidingGroupGridSuspension, "service_providing_group_grid_suspension", *CREATE_UPDATE_DELETE)
        register(serviceProvidingGroupGridSuspensionComment, "service_providing_group_grid_suspension_comment", *CREATE_UPDATE)
        register(serviceProvidingGroupProductSuspension, "service_providing_group_product_suspension", *CREATE_UPDATE_DELETE)
        register(
            serviceProvidingGroupProductSuspensionComment,
            "service_providing_group_product_suspension_comment",
            *CREATE_UPDATE,
        )
        register(technicalResource, "technical_resource", *CREATE_UPDATE_DELETE)
        register(accountingPointGridLocation, "accounting_point_grid_location", *CREATE_UPDATE)
    }

    private const val CONTROLLABLE_UNIT_LOOKUP = "${EVENT_PREFIX}controllable_unit.lookup"

    /** The types of the events that lead to notifications. */
    val eventTypes: Set<String> get() = queriesByType.keys + CONTROLLABLE_UNIT_LOOKUP

    /**
     * The query that gives the recipients of the [event], or `null` for event types that do not
     * lead to notifications.
     */
    fun forEvent(event: Event): String? =
        if (event.type == CONTROLLABLE_UNIT_LOOKUP) {
            // lookup of one CU (recipients from the CU) or of an AP in general (recipients from
            // the AP)
            if (event.subjectId != null) controllableUnitLookupCU else controllableUnitLookupAP
        } else {
            queriesByType[event.type]
        }
}
