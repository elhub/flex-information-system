import type { ResourceSummaryField } from "../../../components/ResourceShowLayout";
import { KILO, Scale } from "../../../utils/scales";
import {
  ServiceProvidingGroup,
  ServiceProvidingGroupProductApplication,
} from "../../../generated-client";
import { useGetAllProductTypes } from "../../../product_type/components";
import { useTranslateEnum } from "../../../intl/intl";
import { useParty } from "../../../hooks/party";
import { toDateTimeString } from "../../../util";
import { useApplicationDetailsFields } from "../details/useApplicationDetailsFields";

type Props = {
  spgpa: ServiceProvidingGroupProductApplication | undefined;
  spg: ServiceProvidingGroup | undefined;
  powerScale: Scale;
};

export const useSpgpaShowSummary = ({
  spgpa,
  spg,
  powerScale,
}: Props): ResourceSummaryField[] => {
  const translateEnum = useTranslateEnum();
  const procuringServiceProvider = useParty(
    spgpa?.procuring_system_operator_id,
  );

  if (procuringServiceProvider.error) throw procuringServiceProvider.error;

  const productTypes = useGetAllProductTypes();
  const productTypeNames = productTypes
    ?.filter((pt) => spgpa?.product_type_ids.includes(pt.id))
    .map((pt) => pt.name)
    .join(", ");

  const detailsFields = useApplicationDetailsFields(
    spgpa?.application_details,
    powerScale,
  );

  if (!spgpa) return [];

  // applications without details only have the deprecated fields
  const hasDetails = !!spgpa.application_details;

  return [
    {
      labelKey:
        "service_providing_group_product_application.service_providing_group_id",
      value: spg ? `${spg.name} (#${spg.id})` : undefined,
    },
    {
      labelKey:
        "service_providing_group_product_application.procuring_system_operator_id",
      value: procuringServiceProvider.data?.name,
    },
    {
      labelKey: "service_providing_group_product_application.product_type_ids",
      value: productTypeNames,
    },
    {
      labelKey: "service_providing_group.bidding_zone",
      value: spg?.bidding_zone,
    },
    ...detailsFields,
    {
      shouldShow: !hasDetails,
      labelKey:
        "service_providing_group_product_application.maximum_active_power_up",
      value: spgpa.maximum_active_power_up,
      unit: "W",
      storageScale: KILO,
      displayScale: powerScale,
    },
    {
      shouldShow: !hasDetails,
      labelKey:
        "service_providing_group_product_application.maximum_active_power_down",
      value: spgpa.maximum_active_power_down,
      unit: "W",
      storageScale: KILO,
      displayScale: powerScale,
    },
    {
      shouldShow: !hasDetails && !!spgpa.ramping_capability,
      labelKey:
        "service_providing_group_product_application.ramping_capability",
      value:
        spgpa.ramping_capability &&
        translateEnum(
          `service_providing_group_product_application.ramping_capability.${spgpa.ramping_capability}`,
        ),
    },
    {
      shouldShow: !hasDetails && !!spgpa.ramping_description,
      labelKey:
        "service_providing_group_product_application.ramping_description",
      value: (
        <span className="whitespace-pre-wrap">{spgpa.ramping_description}</span>
      ),
    },
    {
      shouldShow: !hasDetails && !!spgpa.additional_information,
      labelKey:
        "service_providing_group_product_application.additional_information",
      value: (
        <span className="whitespace-pre-wrap">
          {spgpa.additional_information}
        </span>
      ),
    },
    {
      tooltip: true,
      labelKey: "service_providing_group_product_application.created_at",
      value: toDateTimeString(spgpa.created_at),
    },
    {
      tooltip: true,
      shouldShow: !!spgpa.requested_at,
      labelKey: "service_providing_group_product_application.requested_at",
      value: toDateTimeString(spgpa.requested_at),
    },
    {
      tooltip: true,
      shouldShow: !!spgpa.prequalified_at,
      labelKey: "service_providing_group_product_application.prequalified_at",
      value: toDateTimeString(spgpa.prequalified_at),
    },
    {
      tooltip: true,
      shouldShow: !!spgpa.verified_at,
      labelKey: "service_providing_group_product_application.verified_at",
      value: toDateTimeString(spgpa.verified_at),
    },
    {
      tooltip: true,
      shouldShow: !!spgpa.complete_at,
      labelKey: "service_providing_group_product_application.complete_at",
      value: toDateTimeString(spgpa.complete_at),
    },
    {
      tooltip: true,
      shouldShow: !!spgpa.prequalification_expires_at,
      labelKey:
        "service_providing_group_product_application.prequalification_expires_at",
      value: toDateTimeString(spgpa.prequalification_expires_at),
    },
  ];
};
