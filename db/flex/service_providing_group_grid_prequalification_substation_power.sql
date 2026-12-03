--liquibase formatted sql
-- Manually managed file
-- noqa: disable=all

-- changeset flex:service-providing-group-grid-prequalification-substation-power-create runOnChange:true endDelimiter:--
CREATE OR REPLACE VIEW service_providing_group_grid_prequalification_substation_power
-- security_invoker: RLS applies to the tables read below, so an SO only sees
-- its own grid prequalifications.
--
-- One row per grid prequalification (SPGGP) and substation, with
--   * the CUs and power the SPGGP has now ("own"), and
--   * the power of all CUs that have been approved for the same SO in the
--     same substation ("total approved", at the time of approval).
WITH (security_invoker = true) AS (
    SELECT
        gp.id AS service_providing_group_grid_prequalification_id,
        gp.impacted_system_operator_id,
        t.substation_name,
        t.controllable_unit_count,
        t.maximum_active_power,
        t.total_approved_maximum_active_power
    FROM flex.service_providing_group_grid_prequalification AS gp
        -- Computed per grid prequalification so that the approvals are only
        -- read for the impacted SO of the (filtered) grid prequalification,
        -- not for every SO.
        CROSS JOIN LATERAL (
        WITH current_power_by_station AS (
            -- The current CUs of the SPG of each SPGGP, per substation.
            -- The impacted SO only sees the CUs it is CSO of. A PSO of the SPG sees
            -- all CUs of the group.
            SELECT
                apgl.name AS substation_name,
                COUNT(*) AS controllable_unit_count,
                SUM(cu.maximum_active_power) AS maximum_active_power
            FROM flex.service_providing_group_membership AS spgm
                INNER JOIN flex.controllable_unit AS cu
                    ON spgm.controllable_unit_id = cu.id
                INNER JOIN flex.accounting_point_grid_location AS apgl
                    ON cu.accounting_point_id = apgl.accounting_point_id
            WHERE spgm.service_providing_group_id = gp.service_providing_group_id
                AND spgm.valid_time_range @> current_timestamp
                AND (EXISTS (
                    SELECT 1
                    FROM flex.accounting_point_system_operator AS ap_so
                    WHERE ap_so.accounting_point_id = cu.accounting_point_id
                        AND ap_so.system_operator_id = gp.impacted_system_operator_id
                        AND ap_so.valid_time_range @> current_timestamp
                )
                OR flex.current_party_is_pso_in_spg(gp.service_providing_group_id))
            GROUP BY apgl.name
        ),

        -- The approvals to take a historical snapshot for.
        approved_gp AS (
            SELECT
                gp_a.service_providing_group_id AS spg_id,
                gp_a.impacted_system_operator_id AS so_id,
                gp_a.prequalified_at AS at,
                -- a PSO is responsible for the whole group, see spg_cu_snapshot
                EXISTS (
                    SELECT 1
                    FROM flex.service_providing_group_product_application AS spgpa
                    WHERE spgpa.service_providing_group_id
                        = gp_a.service_providing_group_id
                        AND spgpa.procuring_system_operator_id
                        = gp_a.impacted_system_operator_id
                ) AS is_pso
            FROM flex.service_providing_group_grid_prequalification AS gp_a
            WHERE gp_a.status IN ('approved', 'conditionally_approved')
                AND gp_a.impacted_system_operator_id = gp.impacted_system_operator_id
        ),

        -- The CUs in the SPG as known and valid at prequalified_at.
        snapshot_member AS (
            SELECT
                a.spg_id,
                a.so_id,
                a.at,
                a.is_pso,
                m.controllable_unit_id AS cu_id
            FROM approved_gp AS a
                INNER JOIN flex.service_providing_group_membership AS m
                    ON m.service_providing_group_id = a.spg_id
                        AND m.record_time_range @> a.at
                        AND m.valid_time_range @> a.at
            UNION
            SELECT
                a.spg_id,
                a.so_id,
                a.at,
                a.is_pso,
                mh.controllable_unit_id AS cu_id
            FROM approved_gp AS a
                INNER JOIN flex.service_providing_group_membership_history AS mh
                    ON mh.service_providing_group_id = a.spg_id
                        AND mh.record_time_range @> a.at
                        AND mh.valid_time_range @> a.at
        ),

        -- The CU as known at prequalified_at, including its power at that time.
        snapshot_cu AS (
            SELECT
                sm.spg_id,
                sm.so_id,
                sm.cu_id,
                sm.is_pso,
                sm.at,
                c.accounting_point_id,
                c.maximum_active_power AS power
            FROM snapshot_member AS sm
                INNER JOIN flex.controllable_unit AS c
                    ON sm.cu_id = c.id AND c.record_time_range @> sm.at
            UNION ALL
            SELECT
                sm.spg_id,
                sm.so_id,
                sm.cu_id,
                sm.is_pso,
                sm.at,
                ch.accounting_point_id,
                ch.maximum_active_power AS power
            FROM snapshot_member AS sm
                INNER JOIN flex.controllable_unit_history AS ch
                    ON sm.cu_id = ch.id AND ch.record_time_range @> sm.at
        ),

        -- Compute the historical snapshot per approval before joining current memberships.
        -- This is the set based equivalent of calling flex.spg_cu_snapshot for each
        -- approval, which is very slow because RLS is evaluated in every call.
        -- Keep the two in sync. Limited to the CUs the SO is CSO of (or all CUs
        -- if the SO is PSO).
        approval_snapshot AS MATERIALIZED (
            SELECT DISTINCT
                sc.spg_id,
                sc.so_id,
                sc.cu_id,
                sc.at,
                sc.power
            FROM snapshot_cu AS sc
            WHERE sc.is_pso
                OR EXISTS (
                    SELECT 1
                    FROM flex.accounting_point_system_operator AS ap_so
                    WHERE ap_so.accounting_point_id = sc.accounting_point_id
                        AND ap_so.system_operator_id = sc.so_id
                        AND ap_so.valid_time_range @> current_timestamp
                )
        ),

        -- Check membership in the same SPG before counting a CU only once per SO.
        -- A CU should only be in one group, but if it is approved more than once
        -- the power at the most recent approval is used.
        approved_cu AS (
            SELECT DISTINCT ON (s.so_id, s.cu_id)
                s.so_id,
                s.cu_id,
                s.power
            FROM approval_snapshot AS s
                INNER JOIN flex.service_providing_group_membership AS m
                    ON m.service_providing_group_id = s.spg_id
                        AND m.controllable_unit_id = s.cu_id
                        AND m.valid_time_range @> current_timestamp
            ORDER BY s.so_id, s.cu_id, s.at DESC, s.spg_id
        ),

        -- The total per SO and substation, using the power at approval. The
        -- DISTINCT ON above means a CU is counted once. Only the CUs the SO is
        -- CSO of are counted, so no SO can see the power of another SO's CUs.
        -- The substation and the CSO are the current ones.
        -- MATERIALIZED: otherwise the planner (which expects a single row) runs
        -- the whole aggregation again for every row in current_power_by_station
        total_approved AS MATERIALIZED (
            SELECT
                approved_cu.so_id,
                apgl.name AS substation_name,
                SUM(approved_cu.power) AS power
            FROM approved_cu
                INNER JOIN flex.controllable_unit AS cu ON cu.id = approved_cu.cu_id
                INNER JOIN flex.accounting_point_system_operator AS ap_so
                    ON cu.accounting_point_id = ap_so.accounting_point_id
                        AND approved_cu.so_id = ap_so.system_operator_id
                        AND ap_so.valid_time_range @> current_timestamp
                INNER JOIN flex.accounting_point_grid_location AS apgl
                    ON cu.accounting_point_id = apgl.accounting_point_id
            GROUP BY approved_cu.so_id, apgl.name
        )

            SELECT
                own.substation_name,
                own.controllable_unit_count,
                own.maximum_active_power,
                COALESCE(total_approved.power, 0)
                    AS total_approved_maximum_active_power
            FROM current_power_by_station AS own
                LEFT JOIN total_approved USING (substation_name)
        ) AS t
);

-- changeset flex:service-providing-group-grid-prequalification-substation-power-grants-v2 runOnChange:true endDelimiter:;
GRANT SELECT ON TABLE service_providing_group_grid_prequalification_substation_power TO flex_common;
