# Service Providing Group

A group of controllable units to be used in a flexibility product on the market.

For more information about the service providing group (SPG) concept and its
role in the flexibility structure,
see [Conceptual Model and Terminology](../concepts/conceptual-model.md).

## Status transitions for service providing group

The following diagram shows the status and its transitions for service providing
groups.

The service provider is responsible for creating a new service providing group.
Initially, the status is set to `new`. Once the SPG registration is complete,
the service provider updates the status to `active`.
The service provider can terminate the service providing group at any time.
After termination, the status can only be edited by a FIS operator.

[Full Size](../diagrams/service_providing_group_status.png)
|
[Plantuml description](../diagrams/service_providing_group_status.plantuml)
|
[How to read the diagram](./index.md#status)

![Service Providing Group Registration Status](../diagrams/service_providing_group_status.png)

## Relevant links

* [API Documentation](../api/v1/index.html#/operations/list_service_providing_group)
* [Download docx](../download/service_providing_group.docx)

## Fields

| Name                                                                                                   | Description                                                                                                                    | Format                                                                                                                                                                                                         | Reference                     |
|--------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------|
| <a name="field-id" href="#field-id">id</a>                                                             | Unique surrogate key.                                                                                                          | bigint<br/>Read only                                                                                                                                                                                           |                               |
| <a name="field-name" href="#field-name">name</a>                                                       | Free text name of the service providing group.                                                                                 | text<br/>Required<br/>Max length: `128`                                                                                                                                                                        |                               |
| <a name="field-service_provider_id" href="#field-service_provider_id">service_provider_id</a>          | Reference to the `party` (service provider) managing the group.                                                                | bigint<br/>Required<br/>Non-updatable                                                                                                                                                                          | [party.id](party.md#field-id) |
| <a name="field-bidding_zone" href="#field-bidding_zone">bidding_zone</a>                               | The bidding zone that restricts which CUs that can be added to the group. Also known as scheduling area or price area for TSO. | text<br/>One of: `NO1`, `NO2`, `NO3`, `NO4`, `NO5`<br/>Required                                                                                                                                                |                               |
| <a name="field-status" href="#field-status">status</a>                                                 | The status of the group.                                                                                                       | text<br/>One of: `new`, `active`, `inactive`, `terminated`<br/>Default: `new`<br/><br/>Always `new` when created. Can then be updated to the other values. Once `terminated`, only editable by a FIS operator. |                               |
| <a name="field-additional_information" href="#field-additional_information">additional_information</a> | Free text field for extra information about the service providing group if needed.                                             | text                                                                                                                                                                                                           |                               |
| <a name="field-created_at" href="#field-created_at">created_at</a>                                     | When the service providing group was first created.                                                                            | date-time<br/>Read only                                                                                                                                                                                        |                               |
| <a name="field-business_id" href="#field-business_id">business_id</a>                                  | The business identifier of the service providing group. Format depends on `business_id_type`.                                  | text                                                                                                                                                                                                           |                               |
| <a name="field-business_id_type" href="#field-business_id_type">business_id_type</a>                   | The type of the business identifier.                                                                                           | text<br/>One of: `nno_ro`                                                                                                                                                                                      |                               |
| <a name="field-recorded_at" href="#field-recorded_at">recorded_at</a>                                  | When the resource was recorded (created or updated) in the system.                                                             | date-time<br/>Read only                                                                                                                                                                                        |                               |
| <a name="field-recorded_by" href="#field-recorded_by">recorded_by</a>                                  | The identity that recorded the resource.                                                                                       | bigint<br/>Read only                                                                                                                                                                                           |                               |

## Validation Rules

| Validation rule key | Validation rule                                       | Status |
|---------------------|-------------------------------------------------------|--------|
| SPG-VAL001          | An empty service providing group cannot be activated. | DONE   |

## Notifications

| Action         | Recipient       | Comment                  |
|----------------|-----------------|--------------------------|
| create, update | SP              |                          |
| update         | SO on member CU | When status is not `new` |

## Authorization

### Resource Level Authorization

Below is the [RLA](../auth/authz-model.md#resource-level-authorization-rla)
for the
resource. The default policy is **deny**.

#### Anonymous

No policies.

#### Common

| Policy key | Policy                                  | Status |
|------------|-----------------------------------------|--------|
| SPG-COM001 | Read history on SPG that they can read. | DONE   |

#### Balance Responsible Party

No policies.

#### End User

No policies.

#### Energy Supplier

No policies.

#### Flexibility Information System Operator

| Policy key  | Policy                           | Status |
|-------------|----------------------------------|--------|
| SPG-FISO001 | Read, create and update all SPG. | DONE   |

#### Organisation

No policies.

#### System Operator

| Policy key | Policy                                                             | Status |
|------------|--------------------------------------------------------------------|--------|
| SPG-SO001  | Read SPG containing grid prequalification resources they can read. | DONE   |
| SPG-SO002  | Read SPG containing product applications targeted at them.         | DONE   |

#### Service Provider

| Policy key | Policy                                            | Status |
|------------|---------------------------------------------------|--------|
| SPG-SP001  | Read, create and update SPG that belongs to them. | DONE   |

#### Third Party

No policies.

### Field Level Authorization

For party type abbreviations, check
[the authentication docs](../auth/authn-model.md#party-market-actors).

| FIELD                  | ANON | BRP | ES | EU | FISO | SO | SP  | TP | ORG |
|------------------------|------|-----|----|----|------|----|-----|----|-----|
| id                     |      |     |    |    | R    | R  | R   |    |     |
| name                   |      |     |    |    | RCU  | R  | RCU |    |     |
| service_provider_id    |      |     |    |    | RC   | R  | RC  |    |     |
| bidding_zone           |      |     |    |    | RC   | R  | RC  |    |     |
| status                 |      |     |    |    | RCU  | R  | RCU |    |     |
| additional_information |      |     |    |    | RCU  | R  | RCU |    |     |
| business_id            |      |     |    |    | RCU  | R  | R   |    |     |
| business_id_type       |      |     |    |    | RCU  | R  | R   |    |     |
| recorded_at            |      |     |    |    | R    | R  | R   |    |     |
| recorded_by            |      |     |    |    | R    | R  | R   |    |     |
| created_at             |      |     |    |    | R    | R  | R   |    |     |
