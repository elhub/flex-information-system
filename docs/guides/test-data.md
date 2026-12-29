# Test Data

<!-- markdownlint-disable MD033 MD041 MD013-->

Each test user has its own set of test data generated into the system. This includes:

* a set of parties that can be used to interact with the system - one of each
  type
* a set of 1000 accounting points for the test users connecting
  system operator

To facilitate testing across parties, e.g. with multiple service providers,
there is also a "common" set of parties that can be used.

> [!TIP]
> Having a basic understanding of the [authentication
> model](../auth/authn-model.md) will help you understand this page.

## Party setup

Each test user is seeded based on three things

* `user id` - A sequential number - e.g. `34`, often zero-padded to `034`
* `first name` - A _unique_ single-word - e.g. `John`
* `last name` - A single-word - e.g. `Doe`

From these, we generate what we need: GLNs, email, party names, org names etc.

For the rest of this document we use John Doe #34 to explain the test user setup.

## Generated identifiers

We try to ensure that generated identifiers are as real as possible, while still
being synthetic. The following sub-chapters show how we do that for each of the
identifiers.

| Identifier             | Usage               | Description                                                                                                                                   | Example              |
|------------------------|---------------------|-----------------------------------------------------------------------------------------------------------------------------------------------|----------------------|
| Birth date             |                     | `user id` days after 1990-12-31                                                                                                               | 2020-02-03           |
| Social security number | End user            | Birth date + zero-padded `user id`                                                                                                            | 030200 00034         |
| Email                  | Professional user   | Lowercase `first name`.`last name`@flex.test                                                                                                  | `john.doe@flex.test` |
| Organisation number    |                     | `9` + four digits zero-padded `user id` + four digits zero padded increment                                                                   | 900430001            |
| GLN                    | Party id            | `7081` + four digits zero-padded `user id` + four digits zero padded increment + check digit (1)                                              | 7081003400014        |
| EIC-Y                  | Metering grid area  | `50Y-00-` + four digits zero-padded `user id` + four digits zero-padded increment + check digit (2)                                           | 50Y-00-00340001C     |
| GSRN                   | Accounting point id | `70705` + four digits zero-padded `user id` + four digits zero-padded increment for MGA + four digits zero padded increment + check digit (1) | 707050034000100012   |
| GSRN (scenarios)       | Accounting point id | `70706` + four digits zero-padded `user id` + eight digits zero-padded sequence value + check digit (1)                                       | 707060034000000017   |

Notes

1. Read more about GS1/GLN/GSRN
   [check digits](https://www.gs1.org/services/how-calculate-check-digit-manually)
2. Read more on EIC format and check digit at
   [entsoe](https://www.entsoe.eu/data/energy-identification-codes-eic/). If
   check digit becomes zero, then the -00- part is incremented by one until a
   valid check digit is found.

## Generated entities and parties

The party names are set using the test user's first name and just appends
the party abbreviation to it. For example, if the test user's first name is
`John`, the party names will be `John SP`, `John SO`, etc.

For the common test user, the party names are `Felles SP`, `Felles SO`, etc.

For each user we add two person-entities:

1. Personal - identified using soscial security number
    * end user
    * owns a corresponding `end_user` party
2. Professional - idenfied using email
    * intended to log in and act as an actual market party

The professional user has access to act on behalf of parties belonging to three
organisations. The list below shows which organisation entities and parties are
added.

* John CSO AS - for DSO market parties
    * John CSO Alpha
    * John CSO Beta
* John PSO AS - for PSO market party
    * John PSO
* John SP AS - for SP market parties
    * John SP Gamma
    * John SP Delta
* John Kraft AS - for ES market party
    * John Kraft ES
    * John Kraft BRP
* John Strøm AS
    * John Strøm ES
    * John Strøm BRP

In addition to this, there is a end user organisation `John Strømkunde AS`.

There is a single FISO party, `Felles FISO`, in the system. Test users that
are set up with FISO access get a membership for it on the professional entity.

## Metering grid areas

Each CSO has has 5 MGAs with 100 accounting points in each. The MGAs are
distributed in price areas based on the increment, starting from 1. This means
that the MGAs belong to one of the NO1-5 price area each.

There are energy supplier balance responsibility contracts added for all the
MGAs toward the BRP/ES. For each of the accounting points, energy supplier
contracts are added towards the two Kraft/Strøm market parties based on the increment.

* odd -> Kraft
* even -> Strøm

The end user is `John Doe` for Kraft and `John Strømkunde AS` for Strøm.

## Scenarios

Scenarios add extra data on top of an existing account. They are SQL
functions that can be repeated safely.

### `simple_spg`

SP Gamma has a group with three controllable units in CSO Alpha's first MGA.
Both the qualified service provider product application and the group product
application in prequalification are for `manual_frequency_restoration` with
the PSO.

## Test data viewer

Use the input boxes to change the user id, first name and last name.
Your test data will show up below.

> [!TIP]
> The values for the common test user are `1`, `Felles` and `Felles`. The
> viewer defaults to John Doe, user id `34`.
<script type="text/javascript">

    // https://alpinejs.dev/advanced/csp
    document.addEventListener('alpine:init', () => {
        const pad = (n, len) => String(n).padStart(len, '0');
        const gs1Check = (code) => {
            const sum = code.split('').reverse()
                .map((n, i) => n * (i % 2 ? 1 : 3))
                .reduce((sum, n) => sum + n, 0);
            return Math.ceil(sum / 10) * 10 - sum;
        };
        const eicCode = (c) => c === '-' ? 36 : parseInt(c, 36);
        const eicChar = (n) => n === 36 ? '-' : n.toString(36).toUpperCase();
        const eicCheck = (code) => {
            const sum = code.split('')
                .reduce((sum, c, i) => sum + (16 - i) * eicCode(c), 0);
            return eicChar(36 - ((sum - 1) % 37));
        };
        const organisations = [
            { name: 'CSO AS', parties: [
                { name: 'CSO Alpha', type: 'SO' },
                { name: 'CSO Beta', type: 'SO' } ] },
            { name: 'PSO AS', parties: [
                { name: 'PSO', type: 'SO' } ] },
            { name: 'SP AS', parties: [
                { name: 'SP Gamma', type: 'SP' },
                { name: 'SP Delta', type: 'SP' } ] },
            { name: 'Kraft AS', parties: [
                { name: 'Kraft ES', type: 'ES' },
                { name: 'Kraft BRP', type: 'BRP' } ] },
            { name: 'Strøm AS', parties: [
                { name: 'Strøm ES', type: 'ES' },
                { name: 'Strøm BRP', type: 'BRP' } ] },
        ];
        const csoCount = 2;
        const mgasPerCso = 5;
        const accountingPointsPerMga = 100;
        const priceAreas = 5;

        Alpine.data('testdatainfo', () => {
            return {
                userId: 34,
                firstName: 'John',
                lastName: 'Doe',
                csoFilter: '',
                priceAreaFilter: '',
                rowCount: 0,
                setCsoFilter(event) {
                    this.csoFilter = event.target.value;
                    this.refresh();
                },
                setPriceAreaFilter(event) {
                    this.priceAreaFilter = event.target.value;
                    this.refresh();
                },
                gln(increment) {
                    const base = '7081' + pad(this.userId, 4) + pad(increment, 4);
                    return base + gs1Check(base);
                },
                gsrn(mgaIncrement, increment) {
                    const base = '70705' + pad(this.userId, 4)
                        + pad(mgaIncrement, 4) + pad(increment, 4);
                    return base + gs1Check(base);
                },
                eicY(increment) {
                    const user = pad(this.userId, 4) + pad(increment, 4);
                    for (let part = 0; ; part++) {
                        const base = '50Y-' + pad(part, 2) + '-' + user;
                        const check = eicCheck(base);
                        if (check !== '-') return base + check;
                    }
                },
                setFirstName(event) {
                    this.firstName = event.target.value;
                    this.refresh();
                },
                setLastName(event) {
                    this.lastName = event.target.value;
                    this.refresh();
                },
                setUserId(event) {
                    this.userId = Math.max(0, parseInt(event.target.value) || 0);
                    this.refresh();
                },
                get birthDate() {
                    const d = new Date(Date.UTC(1990, 11, 31 + this.userId));
                    return d.getUTCFullYear() + '-' + pad(d.getUTCMonth() + 1, 2)
                        + '-' + pad(d.getUTCDate(), 2);
                },
                get ssn() {
                    const d = this.birthDate.split('-');
                    return d[2] + d[1] + d[0].slice(2) + pad(this.userId, 5);
                },
                get email() {
                    return (this.firstName + '.' + this.lastName).toLowerCase()
                        + '@flex.test';
                },
                get orgs() {
                    let gln = 1;
                    return organisations.map((org, i) => ({
                        name: this.firstName + ' ' + org.name,
                        orgNumber: '9' + pad(this.userId, 4) + pad(i + 1, 4),
                        parties: org.parties.map((p) => ({
                            type: p.type,
                            name: this.firstName + ' ' + p.name,
                            gln: this.gln(gln++),
                        })),
                    }));
                },
                get endUserParties() {
                    return [
                        {
                            name: this.firstName + ' EU',
                            id: this.ssn,
                            owner: this.firstName + ' ' + this.lastName
                                + ' Personal (' + this.ssn + ')',
                        },
                        {
                            name: this.firstName + ' Strømkunde EU',
                            id: '9' + pad(this.userId, 4)
                                + pad(organisations.length + 1, 4),
                            owner: this.firstName + ' Strømkunde AS (9'
                                + pad(this.userId, 4)
                                + pad(organisations.length + 1, 4) + ')',
                        },
                    ];
                },
                get mgas() {
                    const result = [];
                    for (let c = 0; c < csoCount; c++) {
                        const cso = organisations[0].parties[c];
                        for (let i = 1; i <= mgasPerCso; i++) {
                            const increment = c * mgasPerCso + i;
                            result.push({
                                increment: increment,
                                eic: this.eicY(increment),
                                name: this.firstName + ' MGA ' + increment,
                                cso: this.firstName + ' ' + cso.name,
                                priceArea: 'NO' + ((increment - 1) % priceAreas + 1),
                            });
                        }
                    }
                    return result;
                },
                get accountingPoints() {
                    const eu = this.endUserParties;
                    const result = [];
                    for (const mga of this.mgas) {
                        for (let i = 1; i <= accountingPointsPerMga; i++) {
                            result.push({
                                gsrn: this.gsrn(mga.increment, i),
                                cso: mga.cso,
                                priceArea: mga.priceArea,
                                endUser: eu[i % 2 ? 0 : 1].name,
                                endUserId: eu[i % 2 ? 0 : 1].id,
                            });
                        }
                    }
                    return result;
                },
                get csoOptions() {
                    return organisations[0].parties.slice(0, csoCount)
                        .map((p) => ({ value: p.name, label: this.firstName + " " + p.name }));
                },
                get priceAreaOptions() {
                    return Array.from({ length: priceAreas }, (_, i) => 'NO' + (i + 1));
                },
                // Renders the table as one HTML string, computed once per change.
                // Per-row bindings are far too slow for 1000 rows.
                refresh() {
                    const esc = (s) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;');
                    const cso = this.csoFilter;
                    const area = this.priceAreaFilter;
                    const rows = this.accountingPoints.filter((ap) =>
                        (!cso || ap.cso.endsWith(' ' + cso))
                        && (!area || ap.priceArea === area));
                    this.rowCount = rows.length;
                    this.$refs.rows.innerHTML = rows.map((ap) => '<tr><td>' + ap.gsrn
                        + '</td><td>' + esc(ap.cso)
                        + '</td><td>' + ap.priceArea
                        + '</td><td>' + esc(ap.endUser)
                        + '</td><td>' + ap.endUserId + '</td></tr>').join('');
                },
                init() {
                    this.refresh();
                },
            }
        })
    })
</script>
<div id="testdata-gen" x-data="testdatainfo">
    <style type="text/css">
        #testdata-gen input{
            background: transparent;
            border: none;
            border-bottom: solid 1px #ccc;
            padding: 5px;
            transition: padding 0.4s;
        }
        #testdata-gen .input-box {
            margin-bottom: 10px;
        }
    </style>
    <div class="input-box">
        <label for="userId">User id:</label>
        <input id="userId" type="number" :value="userId" @input.debounce.500ms="setUserId" min="0" max="9999" />
    </div>
    <div class="input-box">
        <label for="firstName">First name:</label>
        <input id="firstName" type="text" :value="firstName" @input.debounce.500ms="setFirstName" pattern="[A-Za-z]+" />
    </div>
    <div class="input-box">
        <label for="lastName">Last name:</label>
        <input id="lastName" type="text" :value="lastName" @input.debounce.500ms="setLastName" pattern="[A-Za-z]+" />
    </div>

    <h3>Identifiers</h3>
    <ul>
        <li>Birth date: <span x-text="birthDate"></span></li>
        <li>Social security number (end user): <span x-text="ssn"></span></li>
        <li>Email (professional user): <span x-text="email"></span></li>
    </ul>

    <h3>Organisations and parties</h3>
    <p>
        These are the organisations and parties of <em x-text="firstName"></em>.
        The professional user acts on behalf of all of them.
    </p>
    <ul>
        <template x-for="org in orgs">
            <li>
                <span x-text="org.orgNumber"></span>
                -
                <span x-text="org.name"></span>
                <ul>
                    <template x-for="party in org.parties">
                        <li>
                            <span x-text="party.gln"></span>
                            -
                            <span x-text="party.name"></span>
                            (<span x-text="party.type"></span>)
                        </li>
                    </template>
                </ul>
            </li>
        </template>
    </ul>

    <h3>End user parties</h3>
    <ul>
        <template x-for="eu in endUserParties">
            <li>
                <span x-text="eu.name"></span>
                - owned by <span x-text="eu.owner"></span>
            </li>
        </template>
    </ul>

    <h3>Accounting points</h3>
    <p>
        This list contains 1000 accounting points where
        <em x-text="firstName"></em> is the connecting system operator (CSO).
        Showing <span x-text="rowCount"></span>.
    </p>
    <div class="input-box">
        <label for="csoFilter">CSO:</label>
        <select id="csoFilter" @change="setCsoFilter">
            <option value="">All</option>
            <template x-for="cso in csoOptions">
                <option :value="cso.value" x-text="cso.label"></option>
            </template>
        </select>
        <label for="priceAreaFilter">Price area:</label>
        <select id="priceAreaFilter" @change="setPriceAreaFilter">
            <option value="">All</option>
            <template x-for="area in priceAreaOptions">
                <option :value="area" x-text="area"></option>
            </template>
        </select>
    </div>
    <table>
        <thead>
            <tr>
                <th>Accounting point (GSRN)</th>
                <th>CSO</th>
                <th>Price area</th>
                <th>End user</th>
                <th>End user identifier</th>
            </tr>
        </thead>
        <tbody x-ref="rows"></tbody>
    </table>
</div>
<script src="https://cdn.jsdelivr.net/npm/@alpinejs/csp@3/dist/cdn.min.js"></script>
