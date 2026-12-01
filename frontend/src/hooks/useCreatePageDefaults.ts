import { useMemo } from "react";
import { useSearchParams } from "react-router-dom";

// Reads the query string of a create page and returns it as form defaults,
// e.g. /technical_resource/create?controllable_unit_id=5
// gives { controllable_unit_id: 5 }. Parameters ending in `_id` become numbers.
export const useCreatePageDefaults = (): Record<string, string | number> => {
  const [searchParams] = useSearchParams();
  const search = searchParams.toString();

  return useMemo(() => {
    const defaults: Record<string, string | number> = {};
    for (const [key, value] of new URLSearchParams(search)) {
      const asNumber = Number(value);
      defaults[key] =
        key.endsWith("_id") && value !== "" && Number.isFinite(asNumber)
          ? asNumber
          : value;
    }
    return defaults;
  }, [search]);
};
