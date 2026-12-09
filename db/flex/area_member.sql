--liquibase formatted sql
-- Manually managed file

-- changeset flex:area-member-create runOnChange:true endDelimiter:--
CREATE TABLE IF NOT EXISTS area_member (
    id bigint PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    area_id bigint NOT NULL,
    substation_cluster_id bigint NOT NULL,
    line_id bigint,
    record_time_range tstzrange NOT NULL DEFAULT tstzrange(
        localtimestamp, null, '[)'
    ),
    recorded_by bigint NOT NULL DEFAULT current_identity(),
    CONSTRAINT area_member_area_id_fkey FOREIGN KEY (
        area_id
    ) REFERENCES area (id) ON DELETE CASCADE,
    CONSTRAINT area_member_substation_cluster_id_fkey FOREIGN KEY (
        substation_cluster_id
    ) REFERENCES substation_cluster (id),
    CONSTRAINT area_member_line_id_fkey FOREIGN KEY (
        line_id
    ) REFERENCES line (id)
);

-- changeset flex:area-member-unique-index runOnChange:true endDelimiter:--
CREATE UNIQUE INDEX IF NOT EXISTS area_member_unique_idx
ON area_member (area_id, substation_cluster_id, coalesce(line_id, 0));
