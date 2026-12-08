--liquibase formatted sql
-- Manually managed file

-- changeset flex:api-service-providing-group-grid-prequalification-substation-power-create endDelimiter:-- runOnChange:true
-- A single SELECT with the role conditions in the WHERE clause, rather than a
-- UNION ALL of one SELECT per role: the flex view is large, and the planner
-- pays for every copy of it, even for the branch of a role that is not used.
CREATE OR REPLACE VIEW
api.service_providing_group_grid_prequalification_substation_power
WITH (security_invoker = true) AS (
    SELECT
        sp_power.service_providing_group_grid_prequalification_id,
        sp_power.substation_name,
        sp_power.controllable_unit_count,
        sp_power.maximum_active_power,
        sp_power.total_approved_maximum_active_power
    FROM flex.service_providing_group_grid_prequalification_substation_power
            AS sp_power
    WHERE
        -- RLS: SPGGPPPS-FISO001
        current_role = 'flex_flexibility_information_system_operator'
        OR (
            -- RLS: SPGGPPPS-SO001
            -- (SPGGP-SO002/SO003 also expose the grid prequalifications of
            -- other SOs in the same SPG, hence the explicit filter)
            current_role = 'flex_system_operator'
            AND (
                sp_power.impacted_system_operator_id
                = (SELECT flex.current_party())
                -- RLS: SPGGPPPS-SO002 (PSO of the SPG)
                OR EXISTS (
                    SELECT 1
                    FROM flex.service_providing_group_grid_prequalification AS gp
                    WHERE
                        gp.id
                        = sp_power.service_providing_group_grid_prequalification_id
                        AND flex.current_party_is_pso_in_spg(
                            gp.service_providing_group_id
                        )
                )
            )
        )
);
