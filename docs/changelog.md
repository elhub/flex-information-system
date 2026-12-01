# Changelog

This changelog tracks all changes that are visible in our API.

<!-- markdownlint-disable MD013 -->

## 2026-12-01

* **Shortened the lifetime of access tokens from the token endpoint.**
  For security reasons, access tokens obtained through the token endpoint now only last 10 minutes
  instead of 1 hour.
* **Added session tokens.**
  The `__Host-flex_session` cookie now carries an opaque session token and not a JWT, and the
  access token is in the new `__Host-flex_access` cookie.
* **Required the session cookie on the assume endpoint.**
* **Added a refresh endpoint to the auth API.**
  It issues a new access token with the same claims and rotates the session token. Everything is
  stored in cookies. Users can now keep using the portal without having to log out and in again. API
  clients should keep using the token endpoint.
* **Expired access tokens now give a `HTTP 401` error on the token, assume, and session endpoints.**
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

## 2026-12-11

* **Added `requested_at` field to the _Service Providing Group Product Application_ resource.**
