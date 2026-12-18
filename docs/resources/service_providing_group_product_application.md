# Service Providing Group Product Application

Relation uniquely linking a service providing group and a system operator for a
product type, for the SPG to deliver a product to the SO later.

## Application status transitions

The following diagram shows the status transitions for service providing group
applications. This resource supports the application process and is updated as
it progresses.

The service provider is responsible for creating a new SPG product application.
Initially, the status is set to `requested`. The system operator then must
quickly take over and choose whether the group needs a full prequalification or
only verification, by setting the status to either `prequalification` or
`temporary_qualified`. They are responsible for taking to application to either
`prequalified`, `verified` or `rejected`. When rejecting, the system operator
adds a comment (visible to all involved parties) explaining why, and
whether the service provider can update the application and propose it again
or whether it will be rejected regardless. If it is rejected, the service
provider can then make updates and propose the application again.

While an application is `requested`, the service provider can also withdraw it
by setting the status to `inactive`. An `inactive` application is not processed
and does not make the SPG ready for market. The service provider can put it
back to `requested` later. Inactive applications do not trigger SPG grid
prequalifications.

Once an application moves past `requested`, the system creates an SPG grid
prequalification for the procuring system operator and for each impacted system operator.
The system also checks this regularly, so any missing grid prequalifications are created.

[Full Size](../diagrams/service_providing_group_product_application_status.png)
|
[Graphviz description](../diagrams/service_providing_group_product_application_status.plantuml)
|
[How to read the diagram](./index.md#status)

![Service provider product application status transitions](../diagrams/service_providing_group_product_application_status.png)

## Product-specific details

The details that depend on the product types are stored in two objects, keyed by
product group (see [Product Type](./product_type.md)) and then by product type
`business_id`:

* `application_details`: what the service provider applies for. It also has the
  `additional_information` of the application at the top level.
* `assessment_details`: the response of the procuring system operator. It can be
  updated at any time by the procuring system operator and the FISO.

A group is present in an object if, and only if, at least one of its product
types is applied for, and a product type section is present if, and only if, its
product type is applied for. A details object is replaced as a whole when it is
updated. The `maximum_active_power_up` and `maximum_active_power_down` of a
section are both required, with `0` for a direction that is not offered. They
must be equal for FCR-N.

| Product type                                  | Group                             | Application details                                                                                                                                                                 | Assessment details                                    |
|-----------------------------------------------|-----------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------|
| `automatic_frequency_containment_normal`      | `automatic_frequency_containment` | Group: `service_provider_contact_information` (optional), `technical_contact_information`, `limited_energy_reservoir`, `variable_production_consumption`, `planned_prequalification_test_date` | `maximum_active_power_up` and `_down`, which are equal |
| `automatic_frequency_containment_disturbance` | `automatic_frequency_containment` | Section: `maximum_active_power_up` and `maximum_active_power_down`                                                                                                                  | `maximum_active_power_up` and `_down`                 |
| `manual_frequency_restoration`                | `manual_frequency_restoration`    | Section: `maximum_active_power_up`, `maximum_active_power_down`, `ramping_capability` and `ramping_description`                                                                     | None                                                  |

The group fields are shared by the product types of the group, and are given
once.

The `service_provider_contact_information` and `technical_contact_information`
of the group are objects with the fields `name`, `organization`, `email` and
`phone_number`. The service provider contact is optional, but if it is given it
has at least one of the fields. The technical contact is required and has all of
the fields. The `email` has the format
`<text>@<text>.<text>` without spaces. The `phone_number` has no spaces, and is
either a Norwegian number, with or without `+47`, or a number with `+` and the
country code. Applications for other product types have no details.

Only a single product type, or FCR-N together with FCR-D, can be applied for.
Which product types can be combined can be extended without changing the
structure of the details.

!!! note "Deprecated fields"

    The fields `maximum_active_power_up`, `maximum_active_power_down`,
    `additional_information`, `ramping_capability` and `ramping_description` are
    deprecated, and are replaced by `application_details`. For an application
    with Manual Frequency Restoration as only product type, a client can still
    send them instead of `application_details`: they are then stored as before,
    and `application_details` is filled in from them. An application sent with
    `application_details` has these fields empty, and a request cannot use both.
    They cannot be used for FCR. The rules SPGPA-VAL007 and SPGPA-VAL008 only
    apply to applications without `application_details`, and will be removed
    with the fields.

## Relevant links

* [API Documentation](../api/v1/index.html#/operations/list_service_providing_group_product_application)
* [Download docx](../download/service_providing_group_product_application.docx)

## Fields

| Name                                                                                                                     | Description                                                                                                                       | Format                                                                                                                                               | Reference                                                         |
|--------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------|
| <a name="field-id" href="#field-id">id</a>                                                                               | Unique surrogate identifier.                                                                                                      | bigint<br/>Read only                                                                                                                                 |                                                                   |
| <a name="field-service_providing_group_id" href="#field-service_providing_group_id">service_providing_group_id</a>       | Reference to the service providing group.                                                                                         | bigint<br/>Required<br/>Non-updatable                                                                                                                | [service_providing_group.id](service_providing_group.md#field-id) |
| <a name="field-procuring_system_operator_id" href="#field-procuring_system_operator_id">procuring_system_operator_id</a> | Reference to the procuring system operator.                                                                                       | bigint<br/>Required<br/>Non-updatable                                                                                                                | [party.id](party.md#field-id)                                     |
| <a name="field-product_type_ids" href="#field-product_type_ids">product_type_ids</a>                                     | References to the product types.                                                                                                  | <br/>Required<br/>Array of bigint                                                                                                                    | [product_type.id](product_type.md#field-id)                       |
| <a name="field-status" href="#field-status">status</a>                                                                   | The status of the application.                                                                                                    | text<br/>One of: `requested`, `prequalification`, `temporary_qualified`, `prequalified`, `verified`, `rejected`, `inactive`<br/>Default: `requested` |                                                                   |
| <a name="field-maximum_active_power_up" href="#field-maximum_active_power_up">maximum_active_power_up</a>                | The maximum active power applied for in regulation direction up. Stored in kilowatts.                                             | decimal<br/>Min: `0`<br/>Max: `999999.999`<br/>Multiple of: `0.001`<br/>Deprecated                                                                   |                                                                   |
| <a name="field-maximum_active_power_down" href="#field-maximum_active_power_down">maximum_active_power_down</a>          | The maximum active power applied for in regulation direction down. Stored in kilowatts.                                           | decimal<br/>Min: `0`<br/>Max: `999999.999`<br/>Multiple of: `0.001`<br/>Deprecated                                                                   |                                                                   |
| <a name="field-additional_information" href="#field-additional_information">additional_information</a>                   | Free text field for extra information about the application if needed (bidding periods, unavailabilities, etc).                   | text<br/>Max length: `512`<br/>Deprecated                                                                                                            |                                                                   |
| <a name="field-prequalified_at" href="#field-prequalified_at">prequalified_at</a>                                        | When the product application was last prequalified.                                                                               | date-time                                                                                                                                            |                                                                   |
| <a name="field-verified_at" href="#field-verified_at">verified_at</a>                                                    | When the product application was last verified.                                                                                   | date-time                                                                                                                                            |                                                                   |
| <a name="field-ramping_capability" href="#field-ramping_capability">ramping_capability</a>                               | Whether the service providing group can ramp in accordance with the product requirements during both activation and deactivation. | text<br/>One of: `always`, `partial`, `never`<br/>Deprecated                                                                                         |                                                                   |
| <a name="field-ramping_description" href="#field-ramping_description">ramping_description</a>                            | Free text description of ramping details. Only required for product Manual Frequency Restoration (mFRR).                          | text<br/>Deprecated                                                                                                                                  |                                                                   |
| <a name="field-created_at" href="#field-created_at">created_at</a>                                                       | When the application was first created.                                                                                           | date-time<br/>Read only                                                                                                                              |                                                                   |
| <a name="field-complete_at" href="#field-complete_at">complete_at</a>                                                    | When the application was last marked complete by the procuring system operator.                                                   | date-time                                                                                                                                            |                                                                   |
| <a name="field-requested_at" href="#field-requested_at">requested_at</a>                                                 | When the product application was put to requested.                                                                                | date-time                                                                                                                                            |                                                                   |
| <a name="field-prequalification_expires_at" href="#field-prequalification_expires_at">prequalification_expires_at</a>    | When the prequalification expires.                                                                                                | date-time                                                                                                                                            |                                                                   |
| <a name="field-application_details" href="#field-application_details">application_details</a>                            | What the service provider applies for, keyed by product group and then by product type.                                           | <br/>Object                                                                                                                                          |                                                                   |
| <a name="field-assessment_details" href="#field-assessment_details">assessment_details</a>                               | The response of the procuring system operator, keyed by product group and then by product type.                                   | <br/>Object                                                                                                                                          |                                                                   |
| <a name="field-recorded_at" href="#field-recorded_at">recorded_at</a>                                                    | When the resource was recorded (created or updated) in the system.                                                                | date-time<br/>Read only                                                                                                                              |                                                                   |
| <a name="field-recorded_by" href="#field-recorded_by">recorded_by</a>                                                    | The identity that recorded the resource.                                                                                          | bigint<br/>Read only                                                                                                                                 |                                                                   |

## Validation Rules

| Validation rule key | Validation rule                                                                                                                                            | Status |
|---------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| SPGPA-VAL001        | Product applications can only be created on active SPGs.                                                                                                   | DONE   |
| SPGPA-VAL002        | Product applications can only be created on active system operator product types.                                                                          | DONE   |
| SPGPA-VAL003        | The SP opening the product application must be qualified by the SO or have an ongoing qualification for all the product types.                             | DONE   |
| SPGPA-VAL004        | If `status` is set to `prequalified`, then `prequalified_at` and `prequalification_expires_at` must already be specified in the resource or the request.   | DONE   |
| SPGPA-VAL005        | If `status` is set to `verified`, then `verified_at` must already be specified in the resource or the request.                                             | DONE   |
| SPGPA-VAL006        | If `status` is set to `rejected`, then `prequalified_at`, `verified_at` and `prequalification_expires_at` must be unset in the resource or by the request. | DONE   |
| SPGPA-VAL007        | Deprecated. If `product_type_ids` contains Manual Frequency Restoration and there are no `application_details`, then `ramping_capability` must be set      | DONE   |
| SPGPA-VAL008        | Deprecated. If `product_type_ids` contains Manual Frequency Restoration and there are no `application_details`, then `ramping_description` must be set     | DONE   |
| SPGPA-VAL009        | `product_type_ids` must not be empty.                                                                                                                      | DONE   |
| SPGPA-VAL010        | Product types can be applied for only once per SPG and system operator.                                                                                    | DONE   |
| SPGPA-VAL011        | When `status` is different from `requested` or `rejected`, then `complete_at` must be set in the resource or by the request.                               | DONE   |
| SPGPA-VAL012        | `product_type_ids` must be a single product type, or an allowed combination of product types: FCR-N and FCR-D.                                             | DONE   |
| SPGPA-VAL013        | `application_details` and `assessment_details` must match `product_type_ids` and be valid, see the product-specific details.                               | DONE   |

## Notifications

| Action         | Recipient               | Comment |
|----------------|-------------------------|---------|
| create, update | Procuring SO, SP of SPG |         |

In addition, when the procuring SO rejects an application, the members of the SP
of the SPG with a registered email address receive a generic email. See
[mail](../../docs-dev/mail.md).

## Authorization

### Resource Level Authorization

Below is the [RLA](../auth/authz-model.md#resource-level-authorization-rla)
for the
resource. The default policy is **deny**.

#### Anonymous

No policies.

#### Common

| Policy key   | Policy                                    | Status |
|--------------|-------------------------------------------|--------|
| SPGPA-COM001 | Read history on SPGPA that they can read. | DONE   |

#### Balance Responsible Party

No policies.

#### End User

No policies.

#### Energy Supplier

No policies.

#### Flexibility Information System Operator

| Policy key    | Policy                     | Status |
|---------------|----------------------------|--------|
| SPGPA-FISO001 | Read and update all SPGPA. | DONE   |

#### Organisation

No policies.

#### System Operator

| Policy key  | Policy                                                             | Status |
|-------------|--------------------------------------------------------------------|--------|
| SPGPA-SO001 | Read SPGPA for SPGs that have at least one SPGPA targeting the SO. | DONE   |
| SPGPA-SO002 | Update SPGPA targeting them.                                       | DONE   |
| SPGPA-SO003 | Read SPGPA for SPGs on which they have a grid prequalification.    | DONE   |

#### Service Provider

| Policy key  | Policy                                                                                                                                                            | Status |
|-------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| SPGPA-SP001 | Create and read SPGPA for SPG they are in charge for.                                                                                                             | DONE   |
| SPGPA-SP002 | Update SPGPA for SPG they are in charge for, when the status is `requested`, or set from `requested` to `inactive`, or from `rejected`/`inactive` to `requested`. | DONE   |

#### Third Party

No policies.

### Field Level Authorization

For party type abbreviations, check
[the authentication docs](../auth/authn-model.md#party-market-actors).

| FIELD                        | ANON | BRP | ES | EU | FISO | SO | SP  | TP | ORG |
|------------------------------|------|-----|----|----|------|----|-----|----|-----|
| id                           |      |     |    |    | R    | R  | R   |    |     |
| service_providing_group_id   |      |     |    |    | R    | R  | RC  |    |     |
| procuring_system_operator_id |      |     |    |    | R    | R  | RC  |    |     |
| product_type_ids             |      |     |    |    | RU   | RU | RCU |    |     |
| status                       |      |     |    |    | RU   | RU | RCU |    |     |
| maximum_active_power_up      |      |     |    |    | RU   | R  | RCU |    |     |
| maximum_active_power_down    |      |     |    |    | RU   | R  | RCU |    |     |
| additional_information       |      |     |    |    | RU   | R  | RCU |    |     |
| application_details          |      |     |    |    | RU   | R  | RCU |    |     |
| assessment_details           |      |     |    |    | RU   | RU | R   |    |     |
| prequalified_at              |      |     |    |    | RU   | RU | R   |    |     |
| verified_at                  |      |     |    |    | RU   | RU | R   |    |     |
| ramping_capability           |      |     |    |    | RU   | R  | RCU |    |     |
| ramping_description          |      |     |    |    | RU   | R  | RCU |    |     |
| recorded_at                  |      |     |    |    | R    | R  | R   |    |     |
| recorded_by                  |      |     |    |    | R    | R  | R   |    |     |
| created_at                   |      |     |    |    | R    | R  | R   |    |     |
| complete_at                  |      |     |    |    | RU   | RU | R   |    |     |
| requested_at                 |      |     |    |    | RU   | RU | R   |    |     |
| prequalification_expires_at  |      |     |    |    | RU   | RU | R   |    |     |
