import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { buildListQuery } from "./postgrest";
import { useListState } from "./useListState";
import type { ListFilters, ListInterface } from "./types";

export type ListPage<T> = { data: T[]; count: number };

type Options<T> = {
  queryKey: string;
  // Adds the resource specific params (embed, extra filters) to the list query.
  fetchPage: (
    query: Record<string, string>,
    filters: ListFilters,
  ) => Promise<ListPage<T>>;
  defaultFilters?: ListFilters;
  // Set to false while the default filters are not known yet.
  enabled?: boolean;
};

export const useResourceList = <T>({
  queryKey,
  fetchPage,
  defaultFilters,
  enabled = true,
}: Options<T>) => {
  const state = useListState({
    defaultFilters,
    defaultSort: { field: "id", order: "desc" },
  });
  const { filters, sort, page, perPage } = state;

  const query = useQuery({
    queryKey: [queryKey, "list", { filters, sort, page, perPage }],
    queryFn: () =>
      fetchPage(buildListQuery({ filters, sort, page, perPage }), filters),
    placeholderData: keepPreviousData,
    enabled,
  });

  const list: ListInterface<T> = {
    ...state,
    rows: query.data?.data ?? [],
    total: query.data?.count ?? 0,
    isLoading: !enabled || query.isLoading,
    isError: query.isError,
  };

  return { list };
};
