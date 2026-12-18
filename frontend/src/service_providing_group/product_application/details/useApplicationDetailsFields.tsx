import { useTranslate } from "ra-core";
import {
  LabelValue,
  type LabelValueProps,
} from "../../../components/LabelValue";
import type {
  ContactInformation,
  SpgpaApplicationDetails,
  TechnicalContactInformation,
} from "../../../generated-client";
import { useTranslateEnum } from "../../../intl/intl";
import { IDENTITY, KILO, Scale } from "../../../utils/scales";
import {
  FCR_GROUP,
  FCR_NORMAL,
  FCR_SECTIONS,
  MFRR,
  MFRR_GROUP,
} from "./productApplicationDetails";

const FIELD = "field.service_providing_group_product_application";

const multiline = (value: string) => (
  <span className="whitespace-pre-wrap">{value}</span>
);

const contactDetails = (
  contact: ContactInformation | TechnicalContactInformation,
) =>
  multiline(
    [
      contact.name,
      "organisation" in contact ? contact.organisation : undefined,
      contact.email,
    ]
      .filter(Boolean)
      .join("\n"),
  );

/**
 * The application details as label and value pairs.
 *
 * The labels do not name the product group, since an application has only one product group for now.
 * TODO: decide how to show applications with several product groups.
 */
export const useApplicationDetailsFields = (
  details: SpgpaApplicationDetails | null | undefined,
  powerScale: Scale = IDENTITY,
  size?: LabelValueProps["size"],
): LabelValueProps[] => {
  const translate = useTranslate();
  const translateEnum = useTranslateEnum();

  if (!details) return [];

  const text = (key: string) => translate(`text.spgpa_details.${key}`);
  const yesNo = (value: boolean) => translate(value ? "text.yes" : "text.no");
  const power = (
    label: string,
    value: number | undefined,
  ): LabelValueProps => ({
    label,
    value,
    unit: "W",
    storageScale: KILO,
    displayScale: powerScale,
  });

  const fields: LabelValueProps[] = [];

  const fcr = details[FCR_GROUP];
  if (fcr) {
    fields.push(
      ...(fcr.service_provider_contact_information
        ? [
            {
              label: text("service_provider_contact_information"),
              value: contactDetails(fcr.service_provider_contact_information),
            },
          ]
        : []),
      {
        label: text("technical_contact_information"),
        value: contactDetails(fcr.technical_contact_information),
      },
      {
        label: text("limited_energy_reservoir"),
        value: yesNo(fcr.limited_energy_reservoir),
      },
      {
        label: text("variable_production_consumption"),
        value: yesNo(fcr.variable_production_consumption),
      },
      {
        label: text("planned_prequalification_test_date"),
        value: fcr.planned_prequalification_test_date,
      },
    );
    for (const section of FCR_SECTIONS) {
      const values = fcr[section];
      if (!values) continue;
      const powers =
        section === FCR_NORMAL
          ? [
              power(
                text("maximum_active_power"),
                values.maximum_active_power_up,
              ),
            ]
          : [
              power(
                translate(`${FIELD}.maximum_active_power_up`),
                values.maximum_active_power_up,
              ),
              power(
                translate(`${FIELD}.maximum_active_power_down`),
                values.maximum_active_power_down,
              ),
            ];
      fields.push({
        label: text(`section.${section}`),
        valueAs: "div",
        value: (
          <div className="flex flex-col gap-2">
            {powers.map((field) => (
              <LabelValue key={field.label} size={size} {...field} />
            ))}
          </div>
        ),
      });
    }
  }

  const mfrr = details[MFRR_GROUP]?.[MFRR];
  if (mfrr) {
    fields.push(
      power(
        translate(`${FIELD}.maximum_active_power_up`),
        mfrr.maximum_active_power_up,
      ),
      power(
        translate(`${FIELD}.maximum_active_power_down`),
        mfrr.maximum_active_power_down,
      ),
      {
        label: translate(`${FIELD}.ramping_capability`),
        value: translateEnum(
          `service_providing_group_product_application.ramping_capability.${mfrr.ramping_capability}`,
        ),
      },
      {
        label: translate(`${FIELD}.ramping_description`),
        value: multiline(mfrr.ramping_description),
      },
    );
  }

  if (details.additional_information) {
    fields.push({
      label: translate(`${FIELD}.additional_information`),
      value: multiline(details.additional_information),
    });
  }

  return fields;
};
