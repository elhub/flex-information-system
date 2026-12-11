import { describe, expect, it } from "vitest";
import type { FlexIdentity } from "../../auth";
import {
  buildDefaultFilters,
  buildEmbed,
  IMPACTED_SO_FILTER_SOURCE,
  SPG_NAME_FILTER_SOURCE,
} from "./useServiceProvidingGroupGridPrequalificationList";

const identityWithRole = (role: string) =>
  ({ role, partyID: 42 }) as unknown as FlexIdentity;

describe("grid prequalification list", () => {
  it("defaults the impacted system operator filter to the logged in SO", () => {
    expect(
      buildDefaultFilters(identityWithRole("flex_system_operator")),
    ).toEqual({ [IMPACTED_SO_FILTER_SOURCE]: "42" });
  });

  it("has no default filters for other roles or before login", () => {
    expect(
      buildDefaultFilters(identityWithRole("flex_service_provider")),
    ).toEqual({});
    expect(buildDefaultFilters(undefined)).toEqual({});
  });

  it("left-joins the service providing group by default", () => {
    expect(buildEmbed({})).toBe(
      "service_providing_group,impacted_system_operator",
    );
  });

  it("inner-joins the service providing group when filtering on its name", () => {
    expect(buildEmbed({ [SPG_NAME_FILTER_SOURCE]: "abc" })).toBe(
      "service_providing_group!,impacted_system_operator",
    );
  });
});
