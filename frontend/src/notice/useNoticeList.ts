import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { useGetIdentity } from "ra-core";
import { listNotice } from "../generated-client";
import { getCountAndData } from "../util";
import { buildListQuery } from "../components/list/postgrest";
import { useListState } from "../components/list/useListState";
import type { ListInterface } from "../components/list/types";
import type { Notice } from "../generated-client";

type Query = NonNullable<Parameters<typeof listNotice>[0]>["query"];

export const useNoticeList = () => {
  const { data: identity, isPending: isIdentityPending } = useGetIdentity();
  const partyId = identity?.partyID;

  const state = useListState({
    defaultFilters: {
      "status@in": "active",
      ...(partyId !== undefined && { party_id: String(partyId) }),
    },
    defaultSort: { field: "id", order: "desc" },
  });
  const { filters, sort, page, perPage } = state;

  const query = useQuery({
    queryKey: ["notice", "list", { filters, sort, page, perPage }],
    queryFn: () =>
      listNotice({
        query: {
          ...buildListQuery({ filters, sort, page, perPage }),
          embed: "party",
        } as Query,
        headers: { Prefer: "count=exact" },
      }).then(getCountAndData),
    placeholderData: keepPreviousData,
    // The default filters depend on the party, so wait for the identity.
    enabled: !isIdentityPending,
  });

  const list: ListInterface<Notice> = {
    ...state,
    rows: query.data?.data ?? [],
    total: query.data?.count ?? 0,
    isLoading: isIdentityPending || query.isLoading,
    isError: query.isError,
  };

  return { list };
};
