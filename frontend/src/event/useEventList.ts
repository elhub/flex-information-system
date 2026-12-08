import { listEvent } from "../generated-client";
import type { Event } from "../generated-client";
import { getCountAndData } from "../util";
import { useResourceList } from "../components/list/useResourceList";

type Query = NonNullable<Parameters<typeof listEvent>[0]>["query"];

export const useEventList = () =>
  useResourceList<Event>({
    queryKey: "event",
    fetchPage: (query) =>
      listEvent({
        query: query as Query,
        headers: { Prefer: "count=exact" },
      }).then(getCountAndData),
  });
