import type { ServiceProvidingGroup } from "../../generated-client";
import { useParty } from "../../hooks/party";
import { formatSpgSlug } from "./formatSpgSlug";

export type SpgSlugSource = Pick<
  ServiceProvidingGroup,
  "id" | "bidding_zone" | "service_provider_id" | "service_provider"
>;

export const useSpgSlug = (
  spg: SpgSlugSource | null | undefined,
): string | undefined => {
  const embeddedName = spg?.service_provider?.name;
  const party = useParty(embeddedName ? undefined : spg?.service_provider_id);

  if (!spg) return undefined;
  return formatSpgSlug(spg, embeddedName ?? party.data?.name);
};
