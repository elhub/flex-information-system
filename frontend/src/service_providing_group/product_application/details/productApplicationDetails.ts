import type {
  ProductType,
  SpgpaApplicationDetails,
  SpgpaAssessmentDetails,
  SpgpaAssessmentDetailsFcr,
} from "../../../generated-client";

// Mirrors ProductApplicationRegistry in kbackend, which is what the API validates against.

export const FCR_GROUP = "automatic_frequency_containment";
export const FCR_NORMAL = "automatic_frequency_containment_normal";
export const FCR_DISTURBANCE = "automatic_frequency_containment_disturbance";
export const MFRR_GROUP = "manual_frequency_restoration";
export const MFRR = "manual_frequency_restoration";

export const FCR_SECTIONS = [FCR_NORMAL, FCR_DISTURBANCE] as const;

// the product types that have a section in the application details
const APPLICATION_SECTIONS = new Set<string>([
  FCR_NORMAL,
  FCR_DISTURBANCE,
  MFRR,
]);

// the sets of product types that can be applied for together, besides any single product type
const ALLOWED_COMBINATIONS: string[][] = [[FCR_NORMAL, FCR_DISTURBANCE]];

const LEGACY_FIELDS = [
  "maximum_active_power_up",
  "maximum_active_power_down",
  "ramping_capability",
  "ramping_description",
  "additional_information",
] as const;

type LegacyValues = Partial<
  Record<(typeof LEGACY_FIELDS)[number], unknown | null>
>;

// The product groups of the selected product types that have application details,
// with the product types of each group that have a section, in the order of the selection.
export type DetailsLayout = { group: string; sections: string[] }[];

export const isAllowedCombination = (businessIds: string[]): boolean =>
  businessIds.length <= 1 ||
  ALLOWED_COMBINATIONS.some((allowed) =>
    businessIds.every((id) => allowed.includes(id)),
  );

export const selectedProductTypes = (
  productTypeIds: number[] | undefined,
  productTypes: ProductType[] | undefined,
): ProductType[] =>
  (productTypeIds ?? [])
    .map((id) => productTypes?.find((pt) => pt.id === id))
    .filter((pt): pt is ProductType => pt !== undefined);

export const applicationDetailsLayout = (
  selected: ProductType[],
): DetailsLayout => {
  const layout: DetailsLayout = [];
  for (const pt of selected) {
    if (!APPLICATION_SECTIONS.has(pt.business_id)) continue;
    const group = layout.find((g) => g.group === pt.product_group);
    if (group) {
      group.sections.push(pt.business_id);
    } else {
      layout.push({ group: pt.product_group, sections: [pt.business_id] });
    }
  }
  return layout;
};

type Section = Record<string, unknown>;
type Group = Record<string, unknown>;

// the mFRR section filled in from the deprecated fields, so that their values (e.g. of an older draft) are kept
const mfrrSectionFromLegacy = (legacy: LegacyValues): Section =>
  Object.fromEntries(
    (
      [
        "maximum_active_power_up",
        "maximum_active_power_down",
        "ramping_capability",
        "ramping_description",
      ] as const
    )
      .filter((field) => legacy[field] != null && legacy[field] !== "")
      .map((field) => [field, legacy[field]]),
  );

/**
 * The application details that match the layout: the groups and sections of the layout are kept or added
 * (empty, so that their fields are validated), and the others are removed. Returns null when no selected
 * product type has application details.
 */
export const shapeApplicationDetails = (
  current: SpgpaApplicationDetails | null | undefined,
  layout: DetailsLayout,
  legacy: LegacyValues = {},
): SpgpaApplicationDetails | null => {
  if (layout.length === 0) return null;

  const currentGroups = (current ?? {}) as Record<string, unknown>;
  const shaped: Record<string, unknown> = {};

  const additionalInformation =
    current?.additional_information ?? legacy.additional_information;
  if (additionalInformation != null && additionalInformation !== "") {
    shaped.additional_information = additionalInformation;
  }

  for (const { group, sections } of layout) {
    const currentGroup = (currentGroups[group] ?? {}) as Group;
    const shapedGroup: Group = Object.fromEntries(
      Object.entries(currentGroup).filter(
        ([key]) => !APPLICATION_SECTIONS.has(key),
      ),
    );
    for (const section of sections) {
      const currentSection = currentGroup[section] as Section | undefined;
      shapedGroup[section] =
        currentSection ??
        (section === MFRR ? mfrrSectionFromLegacy(legacy) : {});
    }
    shaped[group] = shapedGroup;
  }

  return shaped as SpgpaApplicationDetails;
};

// Removes the deprecated fields, which the API fills in from the application details.
export const withoutLegacyFields = <T extends Record<string, unknown>>(
  values: T,
): T =>
  Object.fromEntries(
    Object.entries(values).filter(
      ([key]) => !(LEGACY_FIELDS as readonly string[]).includes(key),
    ),
  ) as T;

type Power = { up?: number; down?: number };

type WithPower = {
  maximum_active_power_up?: number | null;
  maximum_active_power_down?: number | null;
  application_details?: SpgpaApplicationDetails | null;
};

/**
 * The maximum active power applied for: the sum over the product type sections of the application details,
 * or the deprecated fields for applications without details.
 */
export const applicationPower = (application: WithPower): Power => {
  const details = application.application_details;
  const sections: Section[] = [];
  const fcr = details?.automatic_frequency_containment;
  if (fcr) {
    for (const section of FCR_SECTIONS) {
      if (fcr[section]) sections.push(fcr[section] as Section);
    }
  }
  const mfrr =
    details?.manual_frequency_restoration?.manual_frequency_restoration;
  if (mfrr) sections.push(mfrr as Section);

  if (sections.length === 0) {
    return {
      up: application.maximum_active_power_up ?? undefined,
      down: application.maximum_active_power_down ?? undefined,
    };
  }

  const sum = (field: string) =>
    sections.reduce((total, s) => total + (Number(s[field]) || 0), 0);
  return {
    up: sum("maximum_active_power_up"),
    down: sum("maximum_active_power_down"),
  };
};

const sortedKeys = (value: unknown): unknown =>
  Array.isArray(value)
    ? value.map(sortedKeys)
    : value !== null && typeof value === "object"
      ? Object.fromEntries(
          Object.keys(value)
            .sort()
            .map((key) => [
              key,
              sortedKeys((value as Record<string, unknown>)[key]),
            ]),
        )
      : value;

// Compares two details objects regardless of the order of their keys, which the database does not keep.
export const sameDetails = (a: unknown, b: unknown): boolean =>
  JSON.stringify(sortedKeys(a ?? null)) ===
  JSON.stringify(sortedKeys(b ?? null));

// The maximum active power of the assessment, as typed: FCR-N has one value for both directions.
export type AssessmentDraft = {
  normal?: string;
  disturbance?: { up: string; down: string };
};

const text = (value: unknown): string => (value == null ? "" : String(value));

/**
 * The assessment to start from: the existing assessment, or else what is applied for. Only the
 * product types of the application details have a section.
 */
export const initialAssessmentDraft = (
  application: SpgpaApplicationDetails | null | undefined,
  assessment: SpgpaAssessmentDetails | null | undefined,
): AssessmentDraft => {
  const source =
    assessment?.automatic_frequency_containment ??
    application?.automatic_frequency_containment;
  const normal = source?.[FCR_NORMAL];
  const disturbance = source?.[FCR_DISTURBANCE];
  const draft: AssessmentDraft = {};
  if (normal) draft.normal = text(normal.maximum_active_power_up);
  if (disturbance) {
    draft.disturbance = {
      up: text(disturbance.maximum_active_power_up),
      down: text(disturbance.maximum_active_power_down),
    };
  }
  return draft;
};

const validPower = (value: string): boolean => {
  const n = Number(value);
  return (
    value.trim() !== "" &&
    Number.isFinite(n) &&
    n >= 0 &&
    n <= 999999.999 &&
    Math.round(n * 1000) / 1000 === n
  );
};

export const isValidAssessmentDraft = (draft: AssessmentDraft): boolean =>
  (draft.normal === undefined || validPower(draft.normal)) &&
  (draft.disturbance === undefined ||
    (validPower(draft.disturbance.up) && validPower(draft.disturbance.down)));

/** The assessment details to send, or null when the draft has no sections. */
export const assessmentDetailsFromDraft = (
  draft: AssessmentDraft,
): SpgpaAssessmentDetails | null => {
  if (draft.normal === undefined && draft.disturbance === undefined) {
    return null;
  }
  const fcr: SpgpaAssessmentDetailsFcr = {};
  if (draft.normal !== undefined) {
    const power = Number(draft.normal);
    fcr[FCR_NORMAL] = {
      maximum_active_power_up: power,
      maximum_active_power_down: power,
    };
  }
  if (draft.disturbance !== undefined) {
    fcr[FCR_DISTURBANCE] = {
      maximum_active_power_up: Number(draft.disturbance.up),
      maximum_active_power_down: Number(draft.disturbance.down),
    };
  }
  return { [FCR_GROUP]: fcr };
};
