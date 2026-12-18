import type { ServiceProvidingGroup } from "../../generated-client";

const NORDIC_MAP: Record<string, string> = {
  æ: "ae",
  ø: "o",
  å: "a",
};

const normalizeWord = (word: string): string =>
  word
    .toLowerCase()
    .replace(/[æøå]/g, (c) => NORDIC_MAP[c])
    .normalize("NFKD")
    .replace(/[^a-z0-9]/g, "");

export const firstWordSlug = (value: string | null | undefined): string =>
  (value ?? "")
    .split(/\s+/)
    .map(normalizeWord)
    .find((word) => word !== "") ?? "";

type SpgSlugInput = Pick<ServiceProvidingGroup, "id" | "bidding_zone">;

export const formatSpgSlug = (
  spg: SpgSlugInput,
  serviceProviderName?: string | null,
): string =>
  [
    "flex",
    `spg${spg.id}`,
    firstWordSlug(serviceProviderName),
    spg.bidding_zone.toLowerCase(),
  ]
    .filter((part) => part !== "")
    .join("-");
