import { listServiceProvidingGroup } from "../generated-client";
import type { ServiceProvidingGroup } from "../generated-client";
import { getCountAndData } from "../util";
import { useResourceList } from "../components/list/useResourceList";

type Query = NonNullable<
  Parameters<typeof listServiceProvidingGroup>[0]
>["query"];

export const useServiceProvidingGroupList = () =>
  useResourceList<ServiceProvidingGroup>({
    queryKey: "service_providing_group",
    fetchPage: (query) =>
      listServiceProvidingGroup({
        query: { ...query, embed: "service_provider" } as Query,
        headers: { Prefer: "count=exact" },
      }).then(getCountAndData),
  });
