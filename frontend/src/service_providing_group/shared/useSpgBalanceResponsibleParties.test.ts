import { describe, expect, it } from "vitest";
import type { ServiceProvidingGroupMembership } from "../../generated-client";
import { collectBalanceResponsibleParties } from "./useSpgBalanceResponsibleParties";

const now = new Date("2026-06-01T12:00:00Z");

const brp = (
  id: number,
  valid_from: string,
  valid_to?: string,
): Record<string, unknown> => ({
  balance_responsible_party_id: id,
  valid_from,
  valid_to,
  balance_responsible_party: { id, name: `BRP ${id}` },
});

const membership = (brps: Record<string, unknown>[]) =>
  ({
    controllable_unit: {
      accounting_point: { balance_responsible_party: brps },
    },
  }) as unknown as ServiceProvidingGroupMembership;

describe("collectBalanceResponsibleParties", () => {
  it("de-duplicates BRPs shared between members", () => {
    const result = collectBalanceResponsibleParties(
      [
        membership([brp(1, "2026-01-01T00:00:00Z")]),
        membership([brp(1, "2026-01-01T00:00:00Z")]),
      ],
      now,
    );
    expect(result.map((p) => p.id)).toEqual([1]);
  });

  it("returns several distinct BRPs", () => {
    const result = collectBalanceResponsibleParties(
      [
        membership([brp(1, "2026-01-01T00:00:00Z")]),
        membership([brp(2, "2026-01-01T00:00:00Z")]),
      ],
      now,
    );
    expect(result.map((p) => p.id)).toEqual([1, 2]);
  });

  it("ignores BRPs that are not valid now", () => {
    const result = collectBalanceResponsibleParties(
      [
        membership([
          brp(1, "2025-01-01T00:00:00Z", "2026-01-01T00:00:00Z"),
          brp(2, "2027-01-01T00:00:00Z"),
          brp(3, "2026-01-01T00:00:00Z"),
        ]),
      ],
      now,
    );
    expect(result.map((p) => p.id)).toEqual([3]);
  });

  it("handles memberships without an embedded accounting point", () => {
    expect(
      collectBalanceResponsibleParties(
        [{} as ServiceProvidingGroupMembership],
        now,
      ),
    ).toEqual([]);
  });
});
