import { EmptyObject } from "react-hook-form";
import { ErrorMessage } from "./generated-client";
import { twMerge } from "tailwind-merge";
import clsx from "clsx";
import { formatDate } from "date-fns";
import { fetchWithRefresh } from "./auth/refresh";
import { API_VERSION } from "./httpConfig";

// count number of fields that are _not_ undefined in an object
// useful for checking if any overrides were provided in input forms
export function countDefinedValues(obj: any): number {
  if (!obj) return 0;
  const values = Object.values(obj);
  return values.reduce((acc: number, val) => {
    if (val !== undefined) {
      return acc + 1;
    }
    return acc;
  }, 0);
}

export type Response<T> =
  | {
      data: T;
      error: undefined;
      response?: { headers: Headers; status?: number };
    }
  | {
      data: undefined;
      response?: { headers: Headers; status?: number };
      error: ErrorMessage | EmptyObject;
    };

// Error thrown for failed API calls. Keeps the HTTP status, so that auth errors
// (401/403) can be recognised, and the fields of the error body.
export class ApiError extends Error {
  status?: number;
  code?: string;
  details?: string | null;
  hint?: string | null;

  constructor(body: Partial<ErrorMessage> | EmptyObject, status?: number) {
    const { code, details, hint, message } = body as Partial<ErrorMessage>;
    super(message ?? "Request failed");
    this.name = "ApiError";
    this.status = status;
    this.code = code;
    this.details = details;
    this.hint = hint;
  }
}

export const throwOnError = <T>(response: Response<T>): NonNullable<T> => {
  const { data, error } = response;
  if (error) {
    throw new ApiError(error, response.response?.status);
  }
  if (data === undefined || data === null) {
    throw new Error("Unexpected empty response");
  }
  return data as NonNullable<T>;
};

// A utility function to extract count from response headers and return it along with data
// The request needs prefer header "count=exact" for this to work
export const getCountAndData = <T>(
  response: Response<T>,
): { count: number; data: NonNullable<T> } => {
  const data = throwOnError(response);

  const count = response.response?.headers.get("Content-Range")?.split("/")[1];

  if (!count || count === "*") {
    console.error("Count header is missing or invalid in the response");
    throw new Error("Count header is missing in the response");
  }

  return { count: Number(count), data };
};

// CN is a standard utility function for merging classes
export const cn = (...classes: (string | undefined)[]): string => {
  return twMerge(clsx(classes));
};

// Format a date string (ISO) to "dd.MM.yyyy", or "-" if absent
export const toDateString = (value: string | undefined | null): string => {
  if (!value) return "-";
  return formatDate(value, "dd.MM.yyyy");
};

// Format a date-time string (ISO) to "dd.MM.yyyy HH:mm", or "-" if absent.
// To be used in all places needing to display a date-time value.
export const toDateTimeString = (value: string | undefined | null): string => {
  if (!value) return "-";
  return formatDate(value, "dd.MM.yyyy HH:mm");
};

// Format the elapsed time between two ISO date-time strings as e.g.
// "+1d 12h 4m" (days omitted for durations under 24h, e.g. "+3h 20m").
export const formatDurationDHM = (
  from: string | undefined,
  to: string | undefined,
): string | undefined => {
  if (!from || !to) return undefined;
  const totalMinutes = Math.round(
    (new Date(to).getTime() - new Date(from).getTime()) / 60_000,
  );
  const sign = totalMinutes < 0 ? "-" : "+";
  const absMinutes = Math.abs(totalMinutes);
  const totalHours = Math.floor(absMinutes / 60);
  const minutes = absMinutes % 60;
  const days = Math.floor(totalHours / 24);
  const hours = totalHours % 24;
  const daysPart = days > 0 ? `${days}d ` : "";
  return `${sign}${daysPart}${hours}h ${minutes}m`;
};

// Find all valid records at `now` from a list of time-ranged records
export const findCurrentlyValidRecords = <
  T extends { valid_from?: string; valid_to?: string },
>(
  data: T[] | null | undefined,
  now = new Date(),
): T[] =>
  (data ?? []).filter((record) => {
    const validFrom = record.valid_from ? new Date(record.valid_from) : null;
    const validTo = record.valid_to ? new Date(record.valid_to) : null;

    if (
      validFrom === null ||
      Number.isNaN(validFrom.getTime()) ||
      validFrom > now
    )
      return false;
    if (validTo !== null && (Number.isNaN(validTo.getTime()) || validTo <= now))
      return false;
    return true;
  });

// Find the currently valid record from a list of time-ranged records
export const findCurrentlyValidRecord = <
  T extends { valid_from?: string; valid_to?: string },
>(
  data: T[] | undefined,
): T | undefined => findCurrentlyValidRecords(data)[0];

// Whether timestamp `a` is at or before timestamp `b`. Returns `false` if
// either timestamp is missing.
export const isAtOrBefore = (
  a: string | undefined,
  b: string | undefined,
): boolean =>
  a != null && b != null && new Date(a).getTime() <= new Date(b).getTime();

// TODO: replace all occurrences with calls to a generated API client
export const fetchJSON = async <T>(url: string): Promise<T[]> => {
  const response = await fetchWithRefresh(url, {
    headers: { Accept: "application/json", "Api-Version": API_VERSION },
    credentials: "include",
  });

  if (!response.ok) {
    const detail = await response.text().catch(() => "");
    throw new ApiError(
      {
        message: `API request failed (${response.status} ${response.statusText})${detail ? `: ${detail}` : ""}`,
      },
      response.status,
    );
  }

  return response.json();
};
