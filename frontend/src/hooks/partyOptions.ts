import { useQuery } from "@tanstack/react-query";
import { listParty } from "../generated-client";
import { throwOnError } from "../util";
import type { ListFilterOption } from "../components/list/types";

// Parties of one or more types as options for a select filter.
export const usePartyOptions = (type: string | string[], enabled = true) =>
  useQuery({
    queryKey: ["party", "options", type],
    enabled,
    queryFn: () =>
      listParty({
        query: {
          type: Array.isArray(type) ? `in.(${type.join(",")})` : `eq.${type}`,
          select: "id,name",
          order: "name.asc",
          limit: "1000",
        } as NonNullable<Parameters<typeof listParty>[0]>["query"],
      }).then(throwOnError),
    staleTime: 5 * 60 * 1000,
    select: (parties): ListFilterOption[] =>
      parties.map((p) => ({ value: String(p.id), label: p.name })),
  });
