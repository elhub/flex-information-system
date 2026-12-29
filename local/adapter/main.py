# Adapter API for local development and testing.
from flask import Flask, jsonify
from client.models import (
    AccountingPoint,
    AccountingPointEndUser,
    AccountingPointEndUserEntityType,
    AccountingPointEnergyDirection,
    AccountingPointEnergySupplier,
    AccountingPointMeteringGridArea,
    EnergyDirection,
    GridModel,
    Line,
    MeteringGridArea,
    MeteringGridAreaPriceArea,
    MeteringGridAreaSystemOperator,
    Party,
    PartyType,
    PriceArea,
    Substation,
    SubstationCluster,
)
from datetime import date, datetime, timedelta
from uuid import UUID

app = Flask(__name__)


# These values are just taken from the test data set that is always generated
# in our local test environment.
# Check the db/test_data package for how this stuff is generated.
# Also https://elhub.github.io/flex-information-system/guides/test-data/

TEST_DATA_SUFFIX_TO_EU_ES_MGA = {
    "000": ("13370000000", "1337000000020", "42Y-COMMON-SHA-W"),
    "001": ("13370000001", "1337000100027", "42Y-TEST-SUITE-6"),
    # "002": ("emil.post@example.com", "1337000200024", "42Y-EMIL-POST--Q"),
}


def dev_metering_grid_area_id(user_id: int, mga_increment: int) -> str:
    # Match test_data.eic_y, including its retry when the check character is "-".
    alphabet = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-"
    prefix_increment = 0
    while True:
        prefix = f"50Y-{prefix_increment:02d}-{user_id:04d}{mga_increment:04d}"
        total = sum(
            weight * alphabet.index(char)
            for weight, char in zip(range(16, 1, -1), prefix, strict=True)
        )
        check_char = alphabet[-total % len(alphabet)]
        if check_char != "-":
            return prefix + check_char
        prefix_increment += 1


def dev_accounting_point(
    gsrn: str, user_id: int, mga_increment: int, is_kraft: bool
) -> AccountingPoint:
    # The fixed series alternates Kraft/person and Strøm/organisation;
    # scenario points always belong to Kraft and the personal end user.
    es_prefix = f"7081{user_id:04d}{6 if is_kraft else 8:04d}"
    es_total = sum(
        int(digit) * (1 if position % 2 else 3)
        for position, digit in enumerate(reversed(es_prefix))
    )
    if is_kraft:
        birth_date = date(1990, 12, 31) + timedelta(days=user_id)
        end_user_id = f"{birth_date:%d%m%y}{user_id:05d}"
        entity_type = AccountingPointEndUserEntityType.PERSON
    else:
        end_user_id = f"9{user_id:04d}0006"
        entity_type = AccountingPointEndUserEntityType.ORGANISATION

    valid_from = datetime.fromisoformat("2023-05-01T00:00:00+02:00")
    return AccountingPoint(
        gsrn=gsrn,
        metering_grid_area=[
            AccountingPointMeteringGridArea(
                business_id=dev_metering_grid_area_id(user_id, mga_increment),
                valid_from=valid_from,
            )
        ],
        energy_supplier=[
            AccountingPointEnergySupplier(
                business_id=f"{es_prefix}{-es_total % 10}", valid_from=valid_from
            )
        ],
        end_user=[
            AccountingPointEndUser(
                business_id=end_user_id,
                entity_type=entity_type,
                valid_from=valid_from,
            )
        ],
        latitude=60.3972037,
        longitude=5.3234103,
    )


@app.route("/accounting_point/<string:gsrn>", methods=["GET"])
def read_accounting_point(gsrn: str):
    if len(gsrn) != 18 or not gsrn.isascii() or not gsrn.isdigit():
        return "Invalid gsrn", 400

    if gsrn.startswith(("70705", "70706")):
        user_id = int(gsrn[5:9])
        is_scenario = gsrn.startswith("70706")
        mga_increment = 1 if is_scenario else int(gsrn[9:13])
        if user_id == 0 or not 1 <= mga_increment <= 10:
            return "Invalid local test account or MGA", 404

        return dev_accounting_point(
            gsrn, user_id, mga_increment, is_scenario or int(gsrn[16]) % 2 == 1
        ).to_dict()

    test_data_suffix = gsrn[11:14]

    if test_data_suffix not in TEST_DATA_SUFFIX_TO_EU_ES_MGA:
        return "Invalid local test account", 404

    test_data_eu, test_data_es_gln, test_data_mga = TEST_DATA_SUFFIX_TO_EU_ES_MGA[
        test_data_suffix
    ]

    T1 = datetime.fromisoformat("2023-05-01T00:00:00+02:00")
    T2 = datetime.fromisoformat("2024-01-01T00:00:00+01:00")
    T3 = datetime.fromisoformat("2099-01-01T00:00:00+01:00")

    return AccountingPoint(
        gsrn=gsrn,
        metering_grid_area=[
            AccountingPointMeteringGridArea(
                business_id=test_data_mga,
                valid_from=T1,
            )
        ],
        energy_supplier=[
            AccountingPointEnergySupplier(
                business_id="1337000000020",
                valid_from=T1,
                valid_to=T2,
            ),
            AccountingPointEnergySupplier(
                business_id=test_data_es_gln,
                valid_from=T2,
                valid_to=T3,
            ),
        ],
        end_user=[
            AccountingPointEndUser(
                "13370000000",
                entity_type=AccountingPointEndUserEntityType.PERSON,
                valid_from=T1,
                valid_to=T2,
            ),
            AccountingPointEndUser(
                business_id=test_data_eu,
                entity_type=AccountingPointEndUserEntityType.PERSON,
                valid_from=T2,
            ),
        ],
        energy_direction=[
            AccountingPointEnergyDirection(
                direction=[EnergyDirection.PRODUCTION],
                valid_from=T2,
            )
        ],
    ).to_dict()


# Metering grid areas returned by the adapter, for testing the sync job.
# Always the same data. It starts from the MGA test data (see
# db/test_data/test_data.sql), with a few changes so that the effect of the sync
# job can be checked in the database. Expected result after sync with finalise:
#
# - 31Y-COMMON-SHA-Q: identical to the test data, nothing changes
# - 42Y-COMMON-SHA-W: renamed, the MGA row is updated
#                     + its system operator record is terminated (valid_to set),
#                     the record is updated in place
# - 31Y-TEST-SUITE-0: not active anymore, status becomes inactive
# - 42Y-TEST-SUITE-6: price area record terminated and followed by a new price
#                     area, one record updated + one record created
# - 31Y-EMIL-POST--K: system operator record terminated and followed by a new
#                     system operator, one record updated + one record created
# - 42Y-EMIL-POST--Q: missing, the MGA becomes inactive and its system operator
#                     and price area records are deleted
# - 27YCEST-LA-RE7-U: new MGA, created with its system operator and price area
def _t(iso: str) -> datetime:
    return datetime.fromisoformat(iso)


T_START = _t("2023-10-01T00:00:00+02:00")
T_END_OF_2026 = _t("2026-12-31T00:00:00+01:00")

SO_COMMON = "1337000000044"
SO_TEST = "1337000100041"
SO_EMIL = "1337000200048"

METERING_GRID_AREAS = [
    MeteringGridArea(
        business_id="31Y-COMMON-SHA-Q",
        name="Common Shared AREA 1",
        is_active=True,
        system_operator=[
            MeteringGridAreaSystemOperator(business_id=SO_COMMON, valid_from=T_START),
        ],
        price_area=[
            MeteringGridAreaPriceArea(price_area=PriceArea.NO4, valid_from=T_START),
        ],
    ),
    MeteringGridArea(
        business_id="42Y-COMMON-SHA-W",
        name="Common Shared AREA 2 RENAMED",
        is_active=True,
        system_operator=[
            MeteringGridAreaSystemOperator(
                business_id=SO_COMMON, valid_from=T_START, valid_to=T_END_OF_2026
            ),
        ],
        price_area=[
            MeteringGridAreaPriceArea(price_area=PriceArea.NO3, valid_from=T_START),
        ],
    ),
    MeteringGridArea(
        business_id="31Y-TEST-SUITE-0",
        name="Test Suite AREA 1",
        is_active=False,
        system_operator=[
            MeteringGridAreaSystemOperator(business_id=SO_TEST, valid_from=T_START),
        ],
        price_area=[
            MeteringGridAreaPriceArea(price_area=PriceArea.NO4, valid_from=T_START),
        ],
    ),
    MeteringGridArea(
        business_id="42Y-TEST-SUITE-6",
        name="Test Suite AREA 2",
        is_active=True,
        system_operator=[
            MeteringGridAreaSystemOperator(business_id=SO_TEST, valid_from=T_START),
        ],
        price_area=[
            MeteringGridAreaPriceArea(
                price_area=PriceArea.NO3,
                valid_from=T_START,
                valid_to=_t("2026-01-01T00:00:00+01:00"),
            ),
            MeteringGridAreaPriceArea(
                price_area=PriceArea.NO1,
                valid_from=_t("2026-01-01T00:00:00+01:00"),
            ),
        ],
    ),
    MeteringGridArea(
        business_id="31Y-EMIL-POST--K",
        name="Emil Post AREA 1",
        is_active=True,
        system_operator=[
            MeteringGridAreaSystemOperator(
                business_id=SO_EMIL,
                valid_from=T_START,
                valid_to=_t("2026-01-01T00:00:00+01:00"),
            ),
            MeteringGridAreaSystemOperator(
                business_id=SO_TEST,
                valid_from=_t("2026-01-01T00:00:00+01:00"),
            ),
        ],
        price_area=[
            MeteringGridAreaPriceArea(price_area=PriceArea.NO4, valid_from=T_START),
        ],
    ),
    # 42Y-EMIL-POST--Q is intentionally missing
    MeteringGridArea(
        business_id="27YCEST-LA-RE7-U",
        name="K-RIS AREA 51",
        is_active=True,
        system_operator=[
            MeteringGridAreaSystemOperator(business_id=SO_TEST, valid_from=T_START),
        ],
        price_area=[
            MeteringGridAreaPriceArea(price_area=PriceArea.NO2, valid_from=T_START),
        ],
    ),
]


@app.route("/metering_grid_area", methods=["GET"])
def read_metering_grid_areas():
    return jsonify([mga.to_dict() for mga in METERING_GRID_AREAS])


# same as the grid model test data (db/test_data/staging/*.csv)
GRID_MODEL = GridModel(
    substation_clusters=[
        SubstationCluster(
            mrid=UUID("b1000001-0000-4000-8000-000000000001"),
            name="Krus",
            latitude=60.3928,
            longitude=5.324,
        ),
        SubstationCluster(
            mrid=UUID("fa000002-0000-4000-8000-000000000002"),
            name="Kopp",
            latitude=60.2791,
            longitude=5.339,
        ),
        SubstationCluster(
            mrid=UUID("a5000003-0000-4000-8000-000000000003"),
            name="Glass",
            latitude=60.4659,
            longitude=5.321,
        ),
    ],
    substations=[
        Substation(
            mrid=UUID("b1000001-0000-4000-8000-000000000011"),
            name="Bor 132 kV",
            kind="power",
            primary_concessionaire="BKK",
            substation_cluster_mrid=UUID("b1000001-0000-4000-8000-000000000001"),
            voltage_levels=[132.0, 66.0],
            latitude=60.3925,
            longitude=5.3238,
        ),
        Substation(
            mrid=UUID("b1000001-0000-4000-8000-000000000012"),
            name="Sol transformatorstasjon",
            kind="transformer",
            primary_concessionaire="BKK",
            substation_cluster_mrid=UUID("b1000001-0000-4000-8000-000000000001"),
            voltage_levels=[66.0, 11.0],
            latitude=60.3975,
            longitude=5.3269,
        ),
        Substation(
            mrid=UUID("b1000001-0000-4000-8000-000000000013"),
            name="Kobl koblingsstasjon",
            kind="coupling",
            primary_concessionaire="BKK",
            substation_cluster_mrid=UUID("b1000001-0000-4000-8000-000000000001"),
            voltage_levels=[66.0, 11.0],
            latitude=60.3972,
            longitude=5.3234,
        ),
        Substation(
            mrid=UUID("fa000002-0000-4000-8000-000000000021"),
            name="Knorr 132 kV",
            kind="power",
            primary_concessionaire="BKK",
            substation_cluster_mrid=UUID("fa000002-0000-4000-8000-000000000002"),
            voltage_levels=[132.0, 66.0],
            latitude=60.2789,
            longitude=5.3388,
        ),
        Substation(
            mrid=UUID("fa000002-0000-4000-8000-000000000022"),
            name="Banan transformatorstasjon",
            kind="transformer",
            primary_concessionaire="BKK",
            substation_cluster_mrid=UUID("fa000002-0000-4000-8000-000000000002"),
            voltage_levels=[66.0, 22.0],
            latitude=60.2823,
            longitude=5.3577,
        ),
        Substation(
            mrid=UUID("a5000003-0000-4000-8000-000000000031"),
            name="Lett 132 kV",
            kind="power",
            primary_concessionaire="BKK",
            substation_cluster_mrid=UUID("a5000003-0000-4000-8000-000000000003"),
            voltage_levels=[132.0, 66.0],
            latitude=60.4655,
            longitude=5.3215,
        ),
        Substation(
            mrid=UUID("a5000003-0000-4000-8000-000000000032"),
            name="Rese transformatorstasjon",
            kind="transformer",
            primary_concessionaire="BKK",
            substation_cluster_mrid=UUID("a5000003-0000-4000-8000-000000000003"),
            voltage_levels=[66.0, 22.0],
            latitude=60.4662,
            longitude=5.3225,
        ),
    ],
    lines=[
        Line(
            mrid=UUID("11100001-0000-4000-8000-000000000001"),
            name="Linje1",
            from_substation_cluster_mrid=UUID("b1000001-0000-4000-8000-000000000001"),
            to_substation_cluster_mrid=UUID("fa000002-0000-4000-8000-000000000002"),
        ),
        Line(
            mrid=UUID("11100001-0000-4000-8000-000000000002"),
            name="Linje2",
            from_substation_cluster_mrid=UUID("b1000001-0000-4000-8000-000000000001"),
            to_substation_cluster_mrid=UUID("a5000003-0000-4000-8000-000000000003"),
        ),
    ],
)


@app.route("/grid_model", methods=["GET"])
def read_grid_model():
    return jsonify(GRID_MODEL.to_dict())


PARTIES = [
    Party(
        gln="7080000100019",
        org="123456789",
        name="Acme Energy AS",
        type_=PartyType.ENERGY_SUPPLIER,
    ),
    Party(
        gln="7080000100026",
        org="987654321",
        name="Dual Role AS",
        type_=PartyType.SYSTEM_OPERATOR,
    ),
    Party(
        gln="7080000100026",
        org="987654321",
        name="Dual Role AS",
        type_=PartyType.SERVICE_PROVIDER,
    ),
]


@app.route("/parties", methods=["GET"])
def read_parties():
    return jsonify([party.to_dict() for party in PARTIES])


if __name__ == "__main__":
    app.run(host="0.0.0.0", debug=True, port=8080)
