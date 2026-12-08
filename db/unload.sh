#!/usr/bin/env bash
# Empty data from the database by dropping a few schemas
set -euxo pipefail

# check if PGHOST is set
if [ -z "${PGHOST}" ]; then
	echo "PGHOST is not set"
	exit 1
fi

# pg_partman keeps its configuration in the partman schema, which is not
# dropped. Remove the auth.token configuration so that the partitions are
# recreated when the auth schema is loaded again.
psql -X -v ON_ERROR_STOP=1 -d flex -U postgres \
	-c "DELETE FROM partman.part_config WHERE parent_table = 'auth.token';" \
	-c "DROP TABLE IF EXISTS partman.template_auth_token;"

for schema in api notification staging auth flex utils; do
	psql -X -v ON_ERROR_STOP=1 -d flex -U postgres \
		-c "DROP SCHEMA IF EXISTS ${schema} CASCADE;"
done

psql -X -v ON_ERROR_STOP=1 -d flex -U postgres \
	-c "CREATE SCHEMA flex AUTHORIZATION flex;"
