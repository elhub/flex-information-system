import { z } from "zod";
import {
  zServiceProvidingGroupProductApplicationCreateRequest,
  zSpgpaApplicationDetails,
  zSpgpaApplicationDetailsFcr,
  zSpgpaApplicationDetailsMfrr,
  zSpgpaApplicationDetailsMfrrSection,
} from "../../../generated-client/zod.gen";
import type { ProductType } from "../../../generated-client";
import {
  FCR_GROUP,
  FCR_NORMAL,
  applicationDetailsLayout,
  isAllowedCombination,
  selectedProductTypes,
  withoutLegacyFields,
} from "./productApplicationDetails";

// The generated schemas coerce numbers, which turns an empty power field into 0.
const power = z.number().min(0).max(999999.999);
const requiredText = z.string().trim().min(1, "Required").max(512);

const powerSection = z.object({
  maximum_active_power_up: power,
  maximum_active_power_down: power,
});

const applicationDetailsFormSchema = zSpgpaApplicationDetails.extend({
  automatic_frequency_containment: zSpgpaApplicationDetailsFcr
    .extend({
      service_provider_contact_information: requiredText,
      technical_contact_information: requiredText,
      automatic_frequency_containment_normal: powerSection.optional(),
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
  fcrNormalEqualPower: string;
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
  (
    productTypes: ProductType[] | undefined,
    canWriteDetails: boolean,
    messages: SpgpaFormMessages,
  ) =>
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
    if (layout.length === 0) {
      // product types without application details still use the deprecated fields
      for (const field of [
        "maximum_active_power_up",
        "maximum_active_power_down",
      ]) {
        if (data[field] == null) {
          ctx.addIssue({ code: "custom", path: [field], message: "Required" });
        }
      }
      return;
    }

    const normal = data.application_details?.[FCR_GROUP]?.[FCR_NORMAL];
    if (
      canWriteDetails &&
      normal &&
      normal.maximum_active_power_up !== normal.maximum_active_power_down
    ) {
      ctx.addIssue({
        code: "custom",
        path: [
          "application_details",
          FCR_GROUP,
          FCR_NORMAL,
          "maximum_active_power_down",
        ],
        message: messages.fcrNormalEqualPower,
      });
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
