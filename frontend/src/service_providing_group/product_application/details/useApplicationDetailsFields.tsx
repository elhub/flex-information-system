import { useTranslate } from "ra-core";
import type { LabelValueProps } from "../../../components/LabelValue";
import type { SpgpaApplicationDetails } from "../../../generated-client";
import { useTranslateEnum } from "../../../intl/intl";
import { IDENTITY, KILO, Scale } from "../../../utils/scales";
import {
  FCR_GROUP,
  FCR_SECTIONS,
  MFRR,
  MFRR_GROUP,
} from "./productApplicationDetails";

const FIELD = "field.service_providing_group_product_application";

const multiline = (value: string) => (
  <span className="whitespace-pre-wrap">{value}</span>
);

/** The application details as label and value pairs, product group by product group. */
export const useApplicationDetailsFields = (
  details: SpgpaApplicationDetails | null | undefined,
  powerScale: Scale = IDENTITY,
): LabelValueProps[] => {
  const translate = useTranslate();
  const translateEnum = useTranslateEnum();

  if (!details) return [];

  const text = (key: string) => translate(`text.spgpa_details.${key}`);
  const group = (key: string) => text(`group.${key}`);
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
    const prefix = group(FCR_GROUP);
    fields.push(
      {
        label: `${prefix}: ${text("service_provider_contact_information")}`,
        value: fcr.service_provider_contact_information,
      },
      {
        label: `${prefix}: ${text("technical_contact_information")}`,
        value: fcr.technical_contact_information,
      },
      {
        label: `${prefix}: ${text("limited_energy_reservoir")}`,
        value: yesNo(fcr.limited_energy_reservoir),
      },
      {
        label: `${prefix}: ${text("variable_production_consumption")}`,
        value: yesNo(fcr.variable_production_consumption),
      },
      {
        label: `${prefix}: ${text("planned_prequalification_test_date")}`,
        value: fcr.planned_prequalification_test_date,
      },
    );
    for (const section of FCR_SECTIONS) {
      const values = fcr[section];
      if (!values) continue;
      const sectionLabel = text(`section.${section}`);
      fields.push(
        power(
          `${sectionLabel}: ${translate(`${FIELD}.maximum_active_power_up`)}`,
          values.maximum_active_power_up,
        ),
        power(
          `${sectionLabel}: ${translate(`${FIELD}.maximum_active_power_down`)}`,
          values.maximum_active_power_down,
        ),
      );
    }
  }

  const mfrr = details[MFRR_GROUP]?.[MFRR];
  if (mfrr) {
    const prefix = group(MFRR_GROUP);
    fields.push(
      power(
        `${prefix}: ${translate(`${FIELD}.maximum_active_power_up`)}`,
        mfrr.maximum_active_power_up,
      ),
      power(
        `${prefix}: ${translate(`${FIELD}.maximum_active_power_down`)}`,
        mfrr.maximum_active_power_down,
      ),
      {
        label: `${prefix}: ${translate(`${FIELD}.ramping_capability`)}`,
        value: translateEnum(
          `service_providing_group_product_application.ramping_capability.${mfrr.ramping_capability}`,
        ),
      },
      {
        label: `${prefix}: ${translate(`${FIELD}.ramping_description`)}`,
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
