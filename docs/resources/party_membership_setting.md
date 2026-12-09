# Party Membership Setting

Personal settings of an [entity](entity.md) for its
[membership](party_membership.md) of a party. The same entity can have different
settings in each party it is a member of.

There is exactly one party membership setting per party membership. It is
created automatically with the membership, with default values, and removed when
the membership is removed. It can therefore not be created or deleted through
the API, only updated.

## Relevant links

* [API Documentation](../api/v1/index.html#/operations/list_party_membership_setting)
* [Download docx](../download/party_membership_setting.docx)

## Fields

| Name                                                                                                                  | Description                                                                     | Format                                | Reference                                           |
|-----------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------|---------------------------------------|-----------------------------------------------------|
| <a name="field-id" href="#field-id">id</a>                                                                            | Unique surrogate identifier.                                                    | bigint<br/>Read only                  |                                                     |
| <a name="field-party_membership_id" href="#field-party_membership_id">party_membership_id</a>                         | Reference to the party membership that the settings belong to.                  | bigint<br/>Required<br/>Non-updatable | [party_membership.id](party_membership.md#field-id) |
| <a name="field-email_notifications_enabled" href="#field-email_notifications_enabled">email_notifications_enabled</a> | Whether the entity wants to receive email notifications on behalf of the party. | boolean<br/>Default: `True`           |                                                     |
| <a name="field-recorded_at" href="#field-recorded_at">recorded_at</a>                                                 | When the resource was recorded (created or updated) in the system.              | date-time<br/>Read only               |                                                     |
| <a name="field-recorded_by" href="#field-recorded_by">recorded_by</a>                                                 | The identity that recorded the resource.                                        | bigint<br/>Read only                  |                                                     |

## Validation Rules

No validation rules.

## Notifications

No notifications.

## Authorization

### Resource Level Authorization

Below is the [RLA](../auth/authz-model.md#resource-level-authorization-rla)
for the
resource. The default policy is **deny**.

#### Anonymous

No policies.

#### Entity

| Policy key   | Policy                                                    | Status |
|--------------|-----------------------------------------------------------|--------|
| PTYMS-ENT001 | Read and update the PTYMS of their own party memberships. | DONE   |

#### Common

No policies.

#### Balance Responsible Party

No policies.

#### End User

No policies.

#### Energy Supplier

No policies.

#### Flexibility Information System Operator

| Policy key    | Policy          | Status |
|---------------|-----------------|--------|
| PTYMS-FISO001 | Read all PTYMS. | DONE   |

#### Organisation

No policies.

#### System Operator

No policies.

#### Service Provider

No policies.

#### Third Party

No policies.

### Field Level Authorization

For party type abbreviations, check
[the authentication docs](../auth/authn-model.md#party-market-actors).

| FIELD                       | ANON | BRP | ES | EU | FISO | SO | SP | TP | ORG |
|-----------------------------|------|-----|----|----|------|----|----|----|-----|
| id                          |      |     |    |    | R    |    |    |    |     |
| party_membership_id         |      |     |    |    | R    |    |    |    |     |
| email_notifications_enabled |      |     |    |    | R    |    |    |    |     |
| recorded_at                 |      |     |    |    | R    |    |    |    |     |
| recorded_by                 |      |     |    |    | R    |    |    |    |     |
