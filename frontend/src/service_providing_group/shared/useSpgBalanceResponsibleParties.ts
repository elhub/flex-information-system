import { useQuery } from "@tanstack/react-query";
import {
  listServiceProvidingGroupMembership,
  type Party,
  type ServiceProvidingGroupMembership,
} from "../../generated-client";
import { findCurrentlyValidRecords, throwOnError } from "../../util";

// The distinct balance responsible parties currently valid on the accounting
// points of the members of the group.
export const collectBalanceResponsibleParties = (
  memberships: ServiceProvidingGroupMembership[],
  now = new Date(),
): Party[] => {
  const parties = new Map<number, Party>();
  for (const membership of memberships) {
    const brps = findCurrentlyValidRecords(
      membership.controllable_unit?.accounting_point?.balance_responsible_party,
      now,
    );
    for (const brp of brps) {
      if (brp.balance_responsible_party) {
        parties.set(
          brp.balance_responsible_party_id,
          brp.balance_responsible_party,
        );
      }
    }
  }
  return Array.from(parties.values());
};

const fetchSpgBalanceResponsibleParties = async (spgId: number) => {
  const now = new Date();
  const memberships = await listServiceProvidingGroupMembership({
    query: {
      service_providing_group_id: `eq.${spgId}`,
      valid_at: now.toISOString(),
      embed:
        "controllable_unit!(accounting_point!(balance_responsible_party!(balance_responsible_party)))",
    },
  }).then(throwOnError);

  return collectBalanceResponsibleParties(memberships, now);
};

export const useSpgBalanceResponsibleParties = (spgId: number | undefined) =>
  useQuery({
    queryKey: ["spgBalanceResponsibleParties", spgId],
    queryFn: () => fetchSpgBalanceResponsibleParties(spgId ?? 0),
    enabled: !!spgId,
  });
