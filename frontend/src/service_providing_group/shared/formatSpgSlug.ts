import type { ServiceProvidingGroup } from "../../generated-client";

export const firstWord = (value: string | null | undefined): string =>
  (value ?? "")
    .normalize("NFC")
    .split(/[^\p{L}\p{M}\p{N}]+/u)
    .find((part) => part !== "") ?? "";

type SpgSlugInput = Pick<ServiceProvidingGroup, "id" | "bidding_zone">;

export const formatSpgSlug = (
  spg: SpgSlugInput,
  serviceProviderName?: string | null,
): string =>
  ["Flex", `SPG${spg.id}`, firstWord(serviceProviderName), spg.bidding_zone]
    .filter((part) => part !== "")
    .join("-");
