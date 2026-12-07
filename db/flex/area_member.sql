--liquibase formatted sql
-- Manually managed file

-- changeset flex:area-member-create runOnChange:true endDelimiter:--
CREATE TABLE IF NOT EXISTS area_member (
    id bigint PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    area_id bigint NOT NULL,
    substation_id bigint NOT NULL,
    line_id bigint,
    record_time_range tstzrange NOT NULL DEFAULT tstzrange(
        localtimestamp, null, '[)'
    ),
    recorded_by bigint NOT NULL DEFAULT current_identity(),
    CONSTRAINT fk_area_member_area FOREIGN KEY (
        area_id
    ) REFERENCES area (id) ON DELETE CASCADE,
    CONSTRAINT fk_area_member_substation FOREIGN KEY (
        substation_id
    ) REFERENCES substation (id),
    CONSTRAINT fk_area_member_line FOREIGN KEY (
        line_id
    ) REFERENCES line (id)
);

-- changeset flex:area-member-unique-index runOnChange:true endDelimiter:--
CREATE UNIQUE INDEX IF NOT EXISTS area_member_unique_idx
ON area_member (area_id, substation_id, coalesce(line_id, 0));
