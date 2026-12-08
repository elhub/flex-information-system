import { listServiceProvidingGroupProductApplication } from "../../generated-client";
import type { ServiceProvidingGroupProductApplication } from "../../generated-client";
import { getCountAndData } from "../../util";
import { useResourceList } from "../../components/list/useResourceList";

type Query = NonNullable<
  Parameters<typeof listServiceProvidingGroupProductApplication>[0]
>["query"];

// Always inner-join the service providing group so filters on it (name,
// service provider) drop applications that do not match.
const EMBED =
  "service_providing_group!(service_provider,summary),procuring_system_operator";

export const useServiceProvidingGroupProductApplicationList = () =>
  useResourceList<ServiceProvidingGroupProductApplication>({
    queryKey: "service_providing_group_product_application",
    fetchPage: (query) =>
      listServiceProvidingGroupProductApplication({
        query: { ...query, embed: EMBED } as Query,
        headers: { Prefer: "count=exact" },
      }).then(getCountAndData),
  });
