import { z } from "zod";
import {
  zContactEmail,
  zContactPhoneNumber,
  zServiceProvidingGroupProductApplicationCreateRequest,
  zSpgpaApplicationDetails,
  zSpgpaApplicationDetailsFcr,
  zSpgpaApplicationDetailsMfrr,
  zSpgpaApplicationDetailsMfrrSection,
} from "../../../generated-client/zod.gen";
import type { ProductType } from "../../../generated-client";
import {
  FCR_GROUP,
  applicationDetailsLayout,
  isAllowedCombination,
  selectedProductTypes,
  withoutLegacyFields,
} from "./productApplicationDetails";

// The generated schemas coerce numbers, which turns an empty power field into 0.
const power = z.number().min(0).max(999999.999);
const requiredText = z.string().trim().min(1, "Required").max(512);

const trimmed = (value: unknown) =>
  typeof value === "string" ? value.trim() : value;

const emptyToUndefined = (value: unknown) => {
  const text = trimmed(value);
  return text === "" || text === null ? undefined : text;
};

// A missing contact is validated as an empty one, so that the errors are shown on its fields.
const orEmpty = (value: unknown) => value ?? {};

const contactName = z.string().max(256);

// The fields of the service provider contact are optional, but at least one is required (see spgpaFormRefine).
const serviceProviderContact = z.preprocess(
  orEmpty,
  z.object({
    name: z.preprocess(emptyToUndefined, contactName.optional()),
    organization: z.preprocess(emptyToUndefined, contactName.optional()),
    email: z.preprocess(emptyToUndefined, zContactEmail.optional()),
    phone_number: z.preprocess(
      emptyToUndefined,
      zContactPhoneNumber.optional(),
    ),
  }),
);

const technicalContact = z.preprocess(
  orEmpty,
  z.object({
    name: z.preprocess(trimmed, z.string().min(1, "Required").max(256)),
    organization: z.preprocess(trimmed, z.string().min(1, "Required").max(256)),
    email: z.preprocess(
      trimmed,
      z.string().min(1, "Required").pipe(zContactEmail),
    ),
    phone_number: z.preprocess(
      trimmed,
      z.string().min(1, "Required").pipe(zContactPhoneNumber),
    ),
  }),
);

const powerSection = z.object({
  maximum_active_power_up: power,
  maximum_active_power_down: power,
});

// FCR-N has the same power in both directions, so the form has one field, which is sent as both
const symmetricPowerSection = z.preprocess(
  (value) =>
    value && typeof value === "object"
      ? {
          ...value,
          maximum_active_power_down: (value as Record<string, unknown>)
            .maximum_active_power_up,
        }
      : value,
  powerSection,
);

const applicationDetailsFormSchema = zSpgpaApplicationDetails.extend({
  automatic_frequency_containment: zSpgpaApplicationDetailsFcr
    .extend({
      service_provider_contact_information: serviceProviderContact,
      technical_contact_information: technicalContact,
      automatic_frequency_containment_normal: symmetricPowerSection.optional(),
      automatic_frequency_containment_disturbance: powerSection.optional(),
    })
    .optional(),
  manual_frequency_restoration: zSpgpaApplicationDetailsMfrr
    .extend({
      manual_frequency_restoration: zSpgpaApplicationDetailsMfrrSection
        .extend({
          maximum_active_power_up: power,
          maximum_active_power_down: power,
          ramping_description: requiredText,
        })
        .optional(),
    })
    .optional(),
});

export type SpgpaFormMessages = {
  combinationNotAllowed: string;
  contactRequired: string;
};

type FormValues = Record<string, any>;

/**
 * The schema of the product application form, and the checks that depend on the selected product types.
 * When the user cannot write the application details, they are not validated.
 */
export const spgpaFormSchema = (canWriteDetails: boolean) =>
  zServiceProvidingGroupProductApplicationCreateRequest.extend({
    application_details: canWriteDetails
      ? applicationDetailsFormSchema.nullish()
      : z.any(),
  });

export const spgpaFormRefine =
  (productTypes: ProductType[] | undefined, messages: SpgpaFormMessages) =>
  (data: FormValues, ctx: z.RefinementCtx) => {
    const selected = selectedProductTypes(data.product_type_ids, productTypes);

    if (!isAllowedCombination(selected.map((pt) => pt.business_id))) {
      ctx.addIssue({
        code: "custom",
        path: ["product_type_ids"],
        message: messages.combinationNotAllowed,
      });
    }

    const layout = applicationDetailsLayout(selected);

    const contact =
      data.application_details?.[FCR_GROUP]
        ?.service_provider_contact_information;
    if (
      layout.some(({ group }) => group === FCR_GROUP) &&
      contact &&
      !Object.values(contact).some((value) => value != null)
    ) {
      ctx.addIssue({
        code: "custom",
        path: [
          "application_details",
          FCR_GROUP,
          "service_provider_contact_information",
          "name",
        ],
        message: messages.contactRequired,
      });
    }

    if (selected.length > 0 && layout.length === 0) {
      // product types without application details still use the deprecated fields
      for (const field of [
        "maximum_active_power_up",
        "maximum_active_power_down",
      ]) {
        if (data[field] == null) {
          ctx.addIssue({ code: "custom", path: [field], message: "Required" });
        }
      }
    }
  };

// The deprecated fields are left out when the product types have application details,
// since the API fills them in from the details.
export const spgpaFormTransform =
  (productTypes: ProductType[] | undefined) =>
  (data: FormValues): FormValues => {
    const selected = selectedProductTypes(data.product_type_ids, productTypes);
    return applicationDetailsLayout(selected).length > 0
      ? withoutLegacyFields(data)
      : { ...data, application_details: null };
  };
