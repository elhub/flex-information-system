import type { ResourceSummaryField } from "../../components/ResourceShowLayout";
import type { ServiceProvidingGroup } from "../../generated-client";
import { useParty } from "../../hooks/party";
import { useTranslate } from "ra-core";
import { useTranslateEnum } from "../../intl/intl";
import { toDateTimeString } from "../../util";
import { formatSpgSlug } from "../shared/formatSpgSlug";

type Props = {
  spg: ServiceProvidingGroup | undefined;
};

type ServiceProvidingGroupSummaryFields = [
  reference: ResourceSummaryField,
  serviceProvider: ResourceSummaryField,
  biddingZone: ResourceSummaryField,
  businessId: ResourceSummaryField,
  createdAt: ResourceSummaryField,
  additionalInformation: ResourceSummaryField,
];

export const useServiceProvidingGroupShowSummary = ({
  spg,
}: Props): ServiceProvidingGroupSummaryFields => {
  const translate = useTranslate();
  const translateEnum = useTranslateEnum();
  const serviceProvider = useParty(spg?.service_provider_id);

  if (serviceProvider.error) throw serviceProvider.error;

  return [
    {
      label: translate("text.spg_slug"),
      value: spg && formatSpgSlug(spg, serviceProvider.data?.name),
    },
    {
      labelKey: "service_providing_group.service_provider_id",
      value: serviceProvider.data?.name,
    },
    {
      labelKey: "service_providing_group.bidding_zone",
      value:
        spg?.bidding_zone &&
        translateEnum(
          `service_providing_group.bidding_zone.${spg.bidding_zone}`,
        ),
    },
    {
      labelKey: "service_providing_group.business_id",
      value: spg?.business_id,
    },
    {
      labelKey: "service_providing_group.created_at",
      value: spg && toDateTimeString(spg.created_at),
    },
    {
      labelKey: "service_providing_group.additional_information",
      value: spg && spg.additional_information,
      shouldShow: !!spg?.additional_information,
    },
  ];
};
