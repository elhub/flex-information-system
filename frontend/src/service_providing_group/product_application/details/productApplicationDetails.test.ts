import { describe, expect, it } from "vitest";
import type { ProductType } from "../../../generated-client";
import {
  FCR_DISTURBANCE,
  FCR_GROUP,
  FCR_NORMAL,
  MFRR,
  MFRR_GROUP,
  applicationDetailsLayout,
  applicationPower,
  assessmentDetailsFromDraft,
  initialAssessmentDraft,
  isValidAssessmentDraft,
  isAllowedCombination,
  sameDetails,
  shapeApplicationDetails,
} from "./productApplicationDetails";

const productType = (
  id: number,
  business_id: string,
  product_group = business_id,
): ProductType =>
  ({ id, business_id, product_group, name: business_id }) as ProductType;

const fcrN = productType(6, FCR_NORMAL, FCR_GROUP);
const fcrD = productType(10, FCR_DISTURBANCE, FCR_GROUP);
const mfrr = productType(8, MFRR, MFRR_GROUP);
const congestion = productType(1, "manual_congestion");

describe("isAllowedCombination", () => {
  it("allows a single product type and FCR-N with FCR-D", () => {
    expect(isAllowedCombination([MFRR])).toBe(true);
    expect(isAllowedCombination(["manual_congestion"])).toBe(true);
    expect(isAllowedCombination([FCR_DISTURBANCE, FCR_NORMAL])).toBe(true);
  });

  it("rejects other sets of several product types", () => {
    expect(isAllowedCombination([FCR_NORMAL, MFRR])).toBe(false);
    expect(isAllowedCombination(["manual_congestion", "manual_voltage"])).toBe(
      false,
    );
  });
});

describe("applicationDetailsLayout", () => {
  it("groups the product types with details by product group", () => {
    expect(applicationDetailsLayout([fcrN, fcrD])).toEqual([
      { group: FCR_GROUP, sections: [FCR_NORMAL, FCR_DISTURBANCE] },
    ]);
    expect(applicationDetailsLayout([mfrr])).toEqual([
      { group: MFRR_GROUP, sections: [MFRR] },
    ]);
  });

  it("leaves out product types without details", () => {
    expect(applicationDetailsLayout([congestion])).toEqual([]);
  });
});

describe("shapeApplicationDetails", () => {
  const fcrGroup = {
    service_provider_contact_information: { name: "Kari" },
    [FCR_NORMAL]: { maximum_active_power_up: 1, maximum_active_power_down: 1 },
  };

  it("adds an empty section for a newly selected product type and keeps the shared fields", () => {
    const shaped = shapeApplicationDetails(
      { [FCR_GROUP]: fcrGroup } as never,
      applicationDetailsLayout([fcrN, fcrD]),
    );

    expect(shaped).toEqual({
      [FCR_GROUP]: { ...fcrGroup, [FCR_DISTURBANCE]: {} },
    });
  });

  it("removes the section of a deselected product type, and the group of its last product type", () => {
    const current = {
      additional_information: "Text",
      [FCR_GROUP]: {
        ...fcrGroup,
        [FCR_DISTURBANCE]: { maximum_active_power_up: 2 },
      },
    } as never;

    expect(
      shapeApplicationDetails(current, applicationDetailsLayout([fcrN])),
    ).toEqual({ additional_information: "Text", [FCR_GROUP]: fcrGroup });
    expect(
      shapeApplicationDetails(current, applicationDetailsLayout([mfrr])),
    ).toEqual({ additional_information: "Text", [MFRR_GROUP]: { [MFRR]: {} } });
    expect(
      shapeApplicationDetails(current, applicationDetailsLayout([congestion])),
    ).toBeNull();
  });

  it("fills a new mFRR section from the deprecated fields, e.g. of an older draft", () => {
    const shaped = shapeApplicationDetails(
      null,
      applicationDetailsLayout([mfrr]),
      {
        maximum_active_power_up: 5,
        maximum_active_power_down: 4,
        ramping_capability: "always",
        ramping_description: null,
        additional_information: "Text",
      },
    );

    expect(shaped).toEqual({
      additional_information: "Text",
      [MFRR_GROUP]: {
        [MFRR]: {
          maximum_active_power_up: 5,
          maximum_active_power_down: 4,
          ramping_capability: "always",
        },
      },
    });
  });
});

describe("applicationPower", () => {
  it("sums the sections of the application details", () => {
    expect(
      applicationPower({
        maximum_active_power_up: 99,
        application_details: {
          [FCR_GROUP]: {
            [FCR_NORMAL]: {
              maximum_active_power_up: 10,
              maximum_active_power_down: 10,
            },
            [FCR_DISTURBANCE]: {
              maximum_active_power_up: 5,
              maximum_active_power_down: 0,
            },
          },
        } as never,
      }),
    ).toEqual({ up: 15, down: 10 });
  });

  it("uses the deprecated fields when there are no details", () => {
    expect(
      applicationPower({
        maximum_active_power_up: 7,
        maximum_active_power_down: 6,
        application_details: null,
      }),
    ).toEqual({ up: 7, down: 6 });
  });
});

describe("sameDetails", () => {
  it("ignores the order of the keys", () => {
    expect(
      sameDetails({ a: 1, b: { c: 2, d: 3 } }, { b: { d: 3, c: 2 }, a: 1 }),
    ).toBe(true);
    expect(sameDetails({ a: 1 }, { a: 2 })).toBe(false);
    expect(sameDetails(undefined, null)).toBe(true);
  });
});

describe("assessment draft", () => {
  const applied = {
    [FCR_GROUP]: {
      [FCR_NORMAL]: {
        maximum_active_power_up: 100,
        maximum_active_power_down: 100,
      },
      [FCR_DISTURBANCE]: {
        maximum_active_power_up: 50,
        maximum_active_power_down: 0,
      },
    },
  } as never;

  it("starts from what is applied for", () => {
    expect(initialAssessmentDraft(applied, null)).toEqual({
      normal: "100",
      disturbance: { up: "50", down: "0" },
    });
  });

  it("prefers an existing assessment", () => {
    const assessment = {
      [FCR_GROUP]: {
        [FCR_NORMAL]: {
          maximum_active_power_up: 80,
          maximum_active_power_down: 80,
        },
      },
    } as never;
    expect(initialAssessmentDraft(applied, assessment)).toEqual({
      normal: "80",
    });
  });

  it("has no sections without FCR details", () => {
    expect(initialAssessmentDraft(null, null)).toEqual({});
    expect(assessmentDetailsFromDraft({})).toBeNull();
  });

  it("sends FCR-N in both directions", () => {
    expect(
      assessmentDetailsFromDraft({
        normal: "90.5",
        disturbance: { up: "10", down: "0" },
      }),
    ).toEqual({
      [FCR_GROUP]: {
        [FCR_NORMAL]: {
          maximum_active_power_up: 90.5,
          maximum_active_power_down: 90.5,
        },
        [FCR_DISTURBANCE]: {
          maximum_active_power_up: 10,
          maximum_active_power_down: 0,
        },
      },
    });
  });

  it("validates the values", () => {
    expect(isValidAssessmentDraft({ normal: "1.234" })).toBe(true);
    expect(isValidAssessmentDraft({ normal: "" })).toBe(false);
    expect(isValidAssessmentDraft({ normal: "-1" })).toBe(false);
    expect(isValidAssessmentDraft({ normal: "1.2345" })).toBe(false);
    expect(isValidAssessmentDraft({ disturbance: { up: "1", down: "" } })).toBe(
      false,
    );
  });
});
