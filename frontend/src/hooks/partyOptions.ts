import { useQuery } from "@tanstack/react-query";
import { listParty } from "../generated-client";
import { throwOnError } from "../util";
import type { ListFilterOption } from "../components/list/types";
import type { EnumLabel } from "../intl/enum-labels";
import { useTranslateEnum } from "../intl/intl";

// Parties of one or more types as options for a select filter.
// With withType, labels include the party type, e.g. "Acme (Service Provider)".
export const usePartyOptions = (
  type: string | string[],
  enabled = true,
  withType = false,
) => {
  const translateEnum = useTranslateEnum();
  return useQuery({
    queryKey: ["party", "options", type, withType],
    enabled,
    queryFn: () =>
      listParty({
        query: {
          type: Array.isArray(type) ? `in.(${type.join(",")})` : `eq.${type}`,
          select: "id,name,type",
          order: "name.asc",
          limit: "1000",
        } as NonNullable<Parameters<typeof listParty>[0]>["query"],
      }).then(throwOnError),
    staleTime: 5 * 60 * 1000,
    select: (parties): ListFilterOption[] =>
      parties.map((p) => ({
        value: String(p.id),
        label: withType
          ? `${p.name} (${translateEnum(`party.type.${p.type}` as EnumLabel)})`
          : p.name,
      })),
  });
};
