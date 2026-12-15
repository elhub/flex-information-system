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

A simple SPG with 3 controllable units in one CSOs MGA. Complete with product
application etc.

## Test data viewer

Use the input boxes to change the SSN suffix and the user's first name.
Your test data will show up below.

> [!TIP]
> The values for the common test user is `0` and `Felles`.
<script type="text/javascript">

    // https://alpinejs.dev/advanced/csp
    document.addEventListener('alpine:init', () => {
        Alpine.data('testdatainfo', () => {
            return {
                suffix: 0,
                firstName: 'Felles',
                parties: ['BRP','EU','ES','SO','SP','TP','FISO'],
                numAccountingPoints: 1000,
                calculateCheckDigit(code) {
                    const sum = code.split('')
                        .reverse()
                        .map((n, i) => n * (i % 2 ? 1 : 3))
                        .reduce((sum, n) => sum + n, 0)

                    const roundedUp = Math.ceil(sum / 10) * 10;

                    const checkDigit = roundedUp - sum;

                    return checkDigit;
                },
                generateGLN() {
                    var index = this.$data.index;
                    const base = '13370' + this.suffix.toString().padStart(3, '0') + index.toString().padStart(4, '0');
                    return base + this.calculateCheckDigit(base);
                },
                generateGSRN() {
                    var index = this.$data.index - 1;
                    const base = '13370000000' + this.suffix.toString().padStart(3, '0') + index.toString().padStart(3, '0');
                    return base + this.calculateCheckDigit(base);
                },
                setFirstName(event) {
                    this.firstName = event.target.value;
                },
                setSuffix(event) {
                    this.suffix = event.target.value;
                },
                partyName() {
                    var party = this.$data.party;
                    return this.firstName + ' ' + party;
                }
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
        <label for="suffix">SSN Suffix:</label>
        <input id="suffix" type="number" :value="suffix" @input="setSuffix" min="0" max="999" />
    </div>
    <div class="input-box">
        <label for="firstName">User Firstname:</label>
        <input id="firstName" type="text" :value="firstName" @input="setFirstName" pattern="[A-Za-z]+" />
    </div>

    <h3>Parties</h3>
    <p>
        These are the test parties for <em x-text="firstName"></em>.
    </p>
    <ul>
        <template x-for="(party, index) in parties">
            <li>
                <span x-text="generateGLN"></span>
                -
                <span x-text="partyName"></span>
            </li>

        </template>
    </ul>
    <h3>Accounting points</h3>
    <p>
        This list contains 1000 accounting points where
        <em x-text="firstName"></em> is the connecting system operator.
    </p>
    <ul>
        <template x-for="index in numAccountingPoints">
            <li>
                <span x-text="generateGSRN"></span>
            </li>
        </template>
</div>
<script src="https://cdn.jsdelivr.net/npm/@alpinejs/csp@3/dist/cdn.min.js"></script>
