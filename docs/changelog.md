# Changelog

This changelog tracks all changes that are visible in our API.

<!-- markdownlint-disable MD013 -->

## 2026-12-15

* **Added `prequalification_expires_at` field to the _Service Providing Group Product Application_ resource.**
  It holds the time at which the prequalification expires. On update, the field is required for
  `prequalified`, must be empty for `rejected`, and is optional for other statuses. It is not
  changed automatically when the status changes.

## 2026-12-12

* **Added the `product_group` field to the _Product Type_ resource.**
  Product types that share application data are in the same group.
* **Split the Frequency Containment product type into FCR-N and FCR-D.**
  The `automatic_frequency_containment` product type is renamed to
  `automatic_frequency_containment_normal` (FCR-N), and the product type
  `automatic_frequency_containment_disturbance` (FCR-D) is added. Both are in the
  product group `automatic_frequency_containment`. The product type
  `manual_frequency_restoration_disruption` is renamed to
  `manual_frequency_restoration_disturbance`. The ids of the product types do not
  change.
* **Added the `application_details` and `assessment_details` fields to the _Service Providing Group Product Application_ resource.**
  They hold the product-specific details of the application and the response of the procuring system operator,
  keyed by product group and product type. Applications for FCR-N and FCR-D need them.
  They are written with the existing `POST` and `PATCH` endpoints, and are validated by the new rules SPGPA-VAL012 and SPGPA-VAL013.
  The service provider writes `application_details`, and the procuring system operator and the FISO write `assessment_details`.
* **Only a single product type, or FCR-N together with FCR-D, can be applied for in a _Service Providing Group Product Application_.**
* **Deprecated the `maximum_active_power_up`, `maximum_active_power_down`, `additional_information`, `ramping_capability` and `ramping_description` fields of the _Service Providing Group Product Application_ resource.**
  The values are moved to `application_details`. Existing applications keep their values in these fields, and `application_details` is filled in from them.
  Applications with Manual Frequency Restoration as only product type can still be sent with these fields instead of `application_details`.
  Applications sent with `application_details` have these fields empty, and a request cannot use both. The fields cannot be used for other product types,
  and `maximum_active_power_up` and `maximum_active_power_down` are no longer required.

## 2026-12-11

* **Added `requested_at` field to the _Service Providing Group Product Application_ resource.**

## 2026-12-07

* **Added the _Party Membership Setting_ resource.**
  It holds the personal settings of an entity for each of its party memberships, such as whether
  to receive email notifications (`email_notifications_enabled`, enabled by default). One setting is created
  automatically with every party membership. The `GET /party_membership_setting` list endpoint and
  the `PATCH /party_membership_setting/{id}` update endpoint require the `read:data:party_membership_setting`
  and `manage:data:party_membership_setting` scopes respectively. Users can only read and update
  the settings of their own party memberships, and do so without assuming a party.
* **Added the `setting` embedding to the _Party Membership_ resource.**

## 2026-12-01

* **Added a refresh endpoint to the auth API.**
  API clients should keep using the token endpoint.
* **Expired access tokens now give a `HTTP 401` error on the token and session endpoints.**
  This allows the portal to distinguish real failures from cases where a token refresh must be done.

## 2026-11-14

* **Added the _Service Providing Group Grid Prequalification Substation Power_ resource.**
  The `GET /service_providing_group_grid_prequalification_substation_power` list endpoint gives the
  flexible power per substation of a grid prequalification, with the total approved power of the
  substation for the impacted system operator. It requires the `read:data:service_providing_group_grid_prequalification_substation_power` scope.

## 2026-10-13

* **Removed the `client_credentials` grant type from the `/token` endpoint of the auth API.**
  Requests with `grant_type=client_credentials` are no longer accepted.
  Use the `JWT Bearer` grant instead: upload a public key to the entity client and
  authenticate with a self-signed JWT (see [Authentication methods](auth/authn-methods.md)).
* **Removed the `client_secret` field from the _Entity Client_ resource.**

## 2026-09-17

* **Removed default limit on list endpoint**
  This was previously transparently set to 2000.

## 2026-09-07

* **Added `created_at` field to the _Service Providing Group_ resource.**
* **Added `created_at` and `complete_at` fields to the _Service Providing Group Product Application_ resource.**

## 2026-06-08 · Initial release

* **Initial public release of the Flexibility Information System API.**
  All endpoints are available under `Api-Version: 2026-06-08`.
