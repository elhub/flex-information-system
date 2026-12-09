import { listServiceProviderProductApplication } from "../generated-client";
import type { ServiceProviderProductApplication } from "../generated-client";
import { getCountAndData } from "../util";
import { useResourceList } from "../components/list/useResourceList";

type Query = NonNullable<
  Parameters<typeof listServiceProviderProductApplication>[0]
>["query"];

export const useServiceProviderProductApplicationList = () =>
  useResourceList<ServiceProviderProductApplication>({
    queryKey: "service_provider_product_application",
    fetchPage: (query) =>
      listServiceProviderProductApplication({
        query: {
          ...query,
          embed: "service_provider,system_operator",
        } as Query,
        headers: { Prefer: "count=exact" },
      }).then(getCountAndData),
  });
