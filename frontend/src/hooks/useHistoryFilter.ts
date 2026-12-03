import { useSearchParams } from "react-router-dom";

// Reads the given id params from the URL (e.g. ?party_id=7) as a list filter.
// `embedded` holds ids passed as props when the list is shown inside a tab.
export const useHistoryFilter = (
  fields: string[],
  embedded: Record<string, number | string | undefined> = {},
) => {
  const [searchParams] = useSearchParams();
  const filter: Record<string, number> = {};
  for (const field of fields) {
    const value = embedded[field] ?? searchParams.get(field);
    if (value) filter[field] = Number(value);
  }
  return filter;
};
