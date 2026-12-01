# Changelog

This changelog tracks all changes that are visible in our API.

<!-- markdownlint-disable MD013 -->
## 2026-12-01

* **Split the FCR product type in two and added product-specific details to the _Service Providing Group Product Application_ resource.**
  The product type `automatic_frequency_containment` is now FCR-N only, and the new product type
  `automatic_frequency_containment_disturbance` is FCR-D. An application can be for FCR-N, FCR-D or both
  together, and for one product type of any other kind.
  The new fields `application_details` (written by the service provider) and `assessment_details`
  (written by the procuring system operator) hold the product-specific information, see
  [Product-specific details](resources/service_providing_group_product_application.md#product-specific-details).
  Applications for FCR must use them.
* **Deprecated the fields `maximum_active_power_up`, `maximum_active_power_down`, `ramping_capability`,
  `ramping_description` and `additional_information` of the _Service Providing Group Product Application_ resource.**
  They are kept in sync with `application_details` for mFRR, and the maximum active power fields are
  no longer required, and are `null` for FCR.
* **`POST` and `PATCH` of the _Service Providing Group Product Application_ resource are validated for the combination of product types**
  (SPGPA-VAL012) and the details (SPGPA-VAL013). Other product types than FCR can no longer be combined in one application.

## 2026-12-14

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

## 2026-12-11

* **Added `requested_at` field to the _Service Providing Group Product Application_ resource.**
