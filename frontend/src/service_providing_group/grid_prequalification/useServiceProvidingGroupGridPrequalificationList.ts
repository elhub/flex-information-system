import { listServiceProvidingGroupGridPrequalification } from "../../generated-client";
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

export const useServiceProvidingGroupGridPrequalificationList = () =>
  useResourceList<ServiceProvidingGroupGridPrequalification>({
    queryKey: "service_providing_group_grid_prequalification",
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
