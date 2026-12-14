import { useGetIdentity } from "ra-core";
import { listServiceProvidingGroupGridPrequalification } from "../../generated-client";
import type { FlexIdentity } from "../../auth";
import type { ServiceProvidingGroupGridPrequalification } from "../../generated-client";
import { getCountAndData } from "../../util";
import type { ListFilters } from "../../components/list/types";
import { useResourceList } from "../../components/list/useResourceList";

export const SPG_NAME_FILTER_SOURCE = "service_providing_group.name@ilike";

type Query = NonNullable<
  Parameters<typeof listServiceProvidingGroupGridPrequalification>[0]
>["query"];

// Inner-join the service providing group only when filtering on it, so rows
// without a matching group are dropped instead of having an empty embed.
export const buildEmbed = (filters: ListFilters) =>
  `service_providing_group${filters[SPG_NAME_FILTER_SOURCE] ? "!" : ""},impacted_system_operator`;

export const IMPACTED_SO_FILTER_SOURCE = "impacted_system_operator_id@in";

// A system operator starts out seeing the prequalifications that impact them.
export const buildDefaultFilters = (identity?: FlexIdentity): ListFilters =>
  identity?.role === "flex_system_operator"
    ? { [IMPACTED_SO_FILTER_SOURCE]: String(identity.partyID) }
    : {};

export const useServiceProvidingGroupGridPrequalificationList = () => {
  const { data: identity, isPending: isIdentityPending } = useGetIdentity();

  return useResourceList<ServiceProvidingGroupGridPrequalification>({
    queryKey: "service_providing_group_grid_prequalification",
    defaultFilters: buildDefaultFilters(identity as FlexIdentity | undefined),
    enabled: !isIdentityPending,
    fetchPage: (query, filters) =>
      listServiceProvidingGroupGridPrequalification({
        query: {
          ...query,
          // `and` so it does not clash with the user's status filter
          and: "(status.neq.inactive)",
          embed: buildEmbed(filters),
        } as Query,
        headers: { Prefer: "count=exact" },
      }).then(getCountAndData),
  });
};
