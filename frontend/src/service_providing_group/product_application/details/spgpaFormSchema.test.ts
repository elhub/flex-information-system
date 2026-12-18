import { describe, expect, it } from "vitest";
import type { ProductType } from "../../../generated-client";
import { unTypedZodResolver } from "../../../zod";
import {
  FCR_DISTURBANCE,
  FCR_GROUP,
  FCR_NORMAL,
  MFRR,
  MFRR_GROUP,
} from "./productApplicationDetails";
import {
  spgpaFormRefine,
  spgpaFormSchema,
  spgpaFormTransform,
} from "./spgpaFormSchema";

const productTypes = [
  { id: 6, business_id: FCR_NORMAL, product_group: FCR_GROUP },
  { id: 10, business_id: FCR_DISTURBANCE, product_group: FCR_GROUP },
  { id: 8, business_id: MFRR, product_group: MFRR_GROUP },
  {
    id: 1,
    business_id: "manual_congestion",
    product_group: "manual_congestion",
  },
] as ProductType[];

const messages = {
  combinationNotAllowed: "not allowed",
};

const resolve = (values: Record<string, unknown>) =>
  unTypedZodResolver(spgpaFormSchema(true), {
    refine: spgpaFormRefine(productTypes, messages),
    transform: spgpaFormTransform(productTypes),
  })(values, undefined, { fields: {}, shouldUseNativeValidation: false });

const base = {
  service_providing_group_id: 18,
  procuring_system_operator_id: 39,
};

const fcrGroup = {
  service_provider_contact_information: { name: "Kari" },
  technical_contact_information: {
    name: "Ola",
    organization: "Example AS",
    email: "ola@example.org",
    phone_number: "+4798765432",
  },
  limited_energy_reservoir: false,
  variable_production_consumption: true,
  planned_prequalification_test_date: "2026-12-01",
  [FCR_NORMAL]: { maximum_active_power_up: 12 },
};

describe("the product application form", () => {
  it("submits FCR applications without the deprecated fields", async () => {
    const { values, errors } = await resolve({
      ...base,
      product_type_ids: [6],
      maximum_active_power_up: 1,
      ramping_capability: "always",
      application_details: { [FCR_GROUP]: fcrGroup },
    });

    expect(errors).toEqual({});
    expect(values).not.toHaveProperty("maximum_active_power_up");
    expect(values).not.toHaveProperty("ramping_capability");
    expect(values.application_details[FCR_GROUP][FCR_NORMAL]).toEqual({
      maximum_active_power_up: 12,
      maximum_active_power_down: 12,
    });
  });

  it("requires the fields of the groups and sections, without turning an empty power into 0", async () => {
    const { errors } = await resolve({
      ...base,
      product_type_ids: [6, 10],
      application_details: {
        [FCR_GROUP]: {
          ...fcrGroup,
          technical_contact_information: {
            ...fcrGroup.technical_contact_information,
            name: " ",
          },
          limited_energy_reservoir: null,
          [FCR_DISTURBANCE]: { maximum_active_power_up: null },
        },
      },
    });

    const fcrErrors = (errors.application_details as any)[FCR_GROUP];
    expect(fcrErrors.technical_contact_information.name.message).toBe(
      "Required",
    );
    expect(fcrErrors.limited_energy_reservoir.message).toBe("Required");
    expect(fcrErrors[FCR_DISTURBANCE].maximum_active_power_up.message).toBe(
      "Required",
    );
    expect(fcrErrors[FCR_DISTURBANCE].maximum_active_power_down.message).toBe(
      "Required",
    );
  });

  it("requires all of the technical contact fields, and checks the email and phone number", async () => {
    const empty = await resolve({
      ...base,
      product_type_ids: [6],
      application_details: {
        [FCR_GROUP]: { ...fcrGroup, technical_contact_information: undefined },
      },
    });
    const emptyErrors = (empty.errors.application_details as any)[FCR_GROUP]
      .technical_contact_information;
    for (const field of ["name", "organization", "email", "phone_number"]) {
      expect(emptyErrors[field].message).toBe("Required");
    }

    const invalid = await resolve({
      ...base,
      product_type_ids: [6],
      application_details: {
        [FCR_GROUP]: {
          ...fcrGroup,
          technical_contact_information: {
            ...fcrGroup.technical_contact_information,
            email: "ola",
            phone_number: "+47 98 76 54 32",
          },
        },
      },
    });
    const invalidErrors = (invalid.errors.application_details as any)[FCR_GROUP]
      .technical_contact_information;
    expect(invalidErrors.email.message).toBe("Wrong format");
    expect(invalidErrors.phone_number.message).toBe("Wrong format");
  });

  it("leaves out a service provider contact without fields, and omits the empty fields", async () => {
    const none = await resolve({
      ...base,
      product_type_ids: [6],
      application_details: {
        [FCR_GROUP]: {
          ...fcrGroup,
          service_provider_contact_information: { name: " ", email: "" },
        },
      },
    });
    expect(none.errors).toEqual({});
    expect(
      none.values.application_details[FCR_GROUP]
        .service_provider_contact_information,
    ).toBeUndefined();

    const missing = await resolve({
      ...base,
      product_type_ids: [6],
      application_details: {
        [FCR_GROUP]: {
          ...fcrGroup,
          service_provider_contact_information: undefined,
        },
      },
    });
    expect(missing.errors).toEqual({});

    const some = await resolve({
      ...base,
      product_type_ids: [6],
      application_details: {
        [FCR_GROUP]: {
          ...fcrGroup,
          service_provider_contact_information: {
            name: "",
            email: "kari@example.org",
          },
        },
      },
    });
    expect(some.errors).toEqual({});
    expect(
      some.values.application_details[FCR_GROUP]
        .service_provider_contact_information,
    ).toEqual({ email: "kari@example.org" });
  });

  it("sends the one FCR-N power field as both power up and down", async () => {
    const { values, errors } = await resolve({
      ...base,
      product_type_ids: [6],
      application_details: {
        [FCR_GROUP]: {
          ...fcrGroup,
          [FCR_NORMAL]: {
            maximum_active_power_up: 12,
            maximum_active_power_down: 10,
          },
        },
      },
    });

    expect(errors).toEqual({});
    expect(values.application_details[FCR_GROUP][FCR_NORMAL]).toEqual({
      maximum_active_power_up: 12,
      maximum_active_power_down: 12,
    });
  });

  it("requires the FCR-N power", async () => {
    const { errors } = await resolve({
      ...base,
      product_type_ids: [6],
      application_details: { [FCR_GROUP]: { ...fcrGroup, [FCR_NORMAL]: {} } },
    });

    expect(
      (errors.application_details as any)[FCR_GROUP][FCR_NORMAL]
        .maximum_active_power_up.message,
    ).toBe("Required");
  });

  it("rejects combinations of product types that are not allowed", async () => {
    const { errors } = await resolve({
      ...base,
      product_type_ids: [1, 8],
      maximum_active_power_up: 1,
      maximum_active_power_down: 1,
    });

    expect(errors.product_type_ids?.message).toBe("not allowed");
  });

  it("does not require the power before a product type is selected", async () => {
    const { errors } = await resolve({ ...base, product_type_ids: [] });

    expect(errors).not.toHaveProperty("maximum_active_power_up");
    expect(errors).not.toHaveProperty("maximum_active_power_down");
  });

  it("requires the deprecated power fields for product types without details, and sends no details", async () => {
    const missing = await resolve({ ...base, product_type_ids: [1] });
    expect(missing.errors.maximum_active_power_up?.message).toBe("Required");

    const { values, errors } = await resolve({
      ...base,
      product_type_ids: [1],
      maximum_active_power_up: 1,
      maximum_active_power_down: 2,
      application_details: { [MFRR_GROUP]: {} },
    });
    expect(errors).toEqual({});
    expect(values.application_details).toBeNull();
    expect(values.maximum_active_power_down).toBe(2);
  });
});
