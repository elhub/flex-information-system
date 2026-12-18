#!/usr/bin/env bash
set -euo pipefail

# This script generates API models using the Fabrikt OpenAPI generator, for each API spec:
#
#   - the data API:  kbackend/data/static/openapi.json -> no.elhub.flex.api.model.dto.generated
#   - the auth API:  kbackend/auth/static/openapi.json -> no.elhub.flex.auth.model.dto.generated
#
# The source specs use OpenAPI 3.1.0 features that the Kaizen parser (used by Fabrikt)
# does not support. A preprocessed copy is written to a temp file with the following
# transformations applied:
#   - openapi version downgraded to 3.0.1
#   - jsonSchemaDialect removed
#   - type: ["string", "null"] replaced with type: string + nullable: true
#   - links removed from all responses (Kaizen LinkValidator NPE bug)
#   - type removed from any object that also has a $ref sibling (in OAS 3.0,
#     $ref replaces all siblings; keeping type causes Fabrikt to resolve the
#     field as Any? instead of following the $ref to the correct type)
#   - oneOf: [$ref, {type: null}] collapsed to $ref + nullable: true (OAS 3.1
#     nullable $ref pattern; Kaizen resolves this as Any? without the fix)
#   - allOf: [$ref] (single entry) collapsed to a direct $ref (OAS 3.1 pattern
#     for a $ref with sibling constraints; Kaizen resolves this as String without
#     the fix)
#   - format: "bigint" rewritten to format: "int64" so Fabrikt maps the field to kotlin.Long

topdir="$(git rev-parse --show-toplevel)"

# the temp file of the spec being generated, removed on exit if something fails half-way
tmp_spec=""
trap '[ -z "$tmp_spec" ] || rm -f "$tmp_spec"' EXIT

# generate_models <source spec, relative to topdir> <base package> <generated directory, relative to topdir>
generate_models() {
	local source_spec="$1"
	local base_package="$2"
	local generated_dir="$topdir/$3"

	# Write temp file inside topdir so it is accessible via the Docker volume mount
	tmp_spec="$(mktemp "$topdir/.fabrikt-preprocessed-XXXXXX.json")"

	python3 - "$topdir/$source_spec" "$tmp_spec" <<'PYEOF'
import json
import sys

src, dst = sys.argv[1], sys.argv[2]

with open(src) as f:
    spec = json.load(f)

# 1. Downgrade OpenAPI version for Kaizen compatibility
spec["openapi"] = "3.0.1"

# 2. Remove jsonSchemaDialect (3.1-only, breaks Kaizen)
spec.pop("jsonSchemaDialect", None)


def fix_node(obj):
    """Recursively fix all Kaizen-incompatible constructs."""
    if isinstance(obj, dict):
        # 3. Replace type: ["string", "null"] with type: string + nullable: true
        if "type" in obj and isinstance(obj["type"], list):
            types = obj["type"]
            non_null = [t for t in types if t != "null"]
            obj["type"] = non_null[0] if non_null else "string"
            if "null" in types:
                obj["nullable"] = True

        # 4. Remove links from response objects (triggers Kaizen LinkValidator NPE)
        obj.pop("links", None)

        # 5. Remove type when a $ref sibling is present (in OAS 3.0, $ref
        #    replaces all siblings; keeping type causes Fabrikt to resolve the
        #    field as Any? instead of following the $ref to the correct type)
        if "$ref" in obj:
            obj.pop("type", None)

        # 6. Collapse oneOf: [$ref, {type: null}] to $ref + nullable: true
        #    (OAS 3.1 nullable $ref pattern; Kaizen resolves this as Any? without
        #    the fix, because it cannot follow a $ref inside a oneOf)
        #    Also handle array
        one_of = obj.get("oneOf")
        if isinstance(one_of, list) and len(one_of) == 2:
            refs = [e for e in one_of if "$ref" in e or "items" in e]
            nulls = [e for e in one_of if e == {"type": "null"} or e.get("type") == "null"]
            if len(refs) == 1 and len(nulls) == 1:
                obj.pop("oneOf")
                obj.update(refs[0])
                obj["nullable"] = True

        # 7. Collapse allOf: [{ "$ref": "..." }] (single entry) to a direct $ref
        #    (OAS 3.1 pattern for a $ref with sibling constraints; Kaizen resolves
        #    this as String instead of following the $ref to the correct type)
        all_of = obj.get("allOf")
        if isinstance(all_of, list) and len(all_of) == 1 and "$ref" in all_of[0] and len(all_of[0]) == 1:
            nullable = obj.pop("nullable", None)
            obj.pop("allOf")
            obj["$ref"] = all_of[0]["$ref"]
            if nullable is not None:
                obj["nullable"] = nullable

        # 8. Rewrite format: "bigint" to format: "int64" so Fabrikt maps the field to kotlin.Long.
        if obj.get("format") == "bigint":
            obj["format"] = "int64"

        for v in obj.values():
            fix_node(v)
    elif isinstance(obj, list):
        for v in obj:
            fix_node(v)


fix_node(spec)

with open(dst, "w") as f:
    json.dump(spec, f)
PYEOF

	# Path relative to topdir for Docker (workspace is mounted at /workspace)
	local tmp_rel="${tmp_spec#"$topdir/"}"

	# Delete directory first in order to avoid stale models
	rm -rf "$generated_dir"
	mkdir -p "$generated_dir"

	docker run --rm --user "$(id -u):$(id -g)" -v "$topdir":/workspace ghcr.io/fabrikt-io/fabrikt:27.4.2 \
		--output-directory 'kbackend' \
		--base-package "$base_package" \
		--api-file "$tmp_rel" \
		--serialization-library 'kotlinx_serialization' \
		--instant-library 'kotlin_time_instant' \
		--validation-library 'jakarta_validation' \
		--targets 'http_models'

	rm -f "$tmp_spec"
}

generate_models \
	"kbackend/data/static/openapi.json" \
	"no.elhub.flex.api.model.dto.generated" \
	"kbackend/src/main/kotlin/no/elhub/flex/api/model/dto/generated"

# Fix Fabrikt bug: the NoticeData* implementation classes reference the raw
# OpenAPI schema name 'notice_data' as their supertype instead of the generated
# sealed interface name 'NoticeData'.
sed -i 's/) : notice_data$/) : NoticeData/' \
	"$topdir/kbackend/src/main/kotlin/no/elhub/flex/api/model/dto/generated/models/NoticeData"*.kt

generate_models \
	"kbackend/auth/static/openapi.json" \
	"no.elhub.flex.auth.model.dto.generated" \
	"kbackend/src/main/kotlin/no/elhub/flex/auth/model/dto/generated"
