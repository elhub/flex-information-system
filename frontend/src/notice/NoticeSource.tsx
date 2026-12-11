import { useQuery } from "@tanstack/react-query";
import { useRecordContext, useTranslate } from "react-admin";
import { BodyText } from "../components/ui";
import {
  ControllableUnit,
  ServiceProvidingGroupMembership,
  ServiceProvidingGroupProductApplication,
  ServiceProvidingGroupGridPrequalification,
  ServiceProvidingGroupGridSuspension,
  ServiceProvidingGroupProductSuspension,
  ControllableUnitSuspension,
  ControllableUnitServiceProvider,
  ServiceProviderProductApplication,
  ServiceProviderProductSuspension,
  ServiceProvidingGroup,
  AccountingPoint,
  Entity,
  Party,
  listAccountingPoint,
  listControllableUnit,
  listControllableUnitServiceProvider,
  listControllableUnitSuspension,
  listEntity,
  listParty,
  listServiceProviderProductApplication,
  listServiceProviderProductSuspension,
  listServiceProvidingGroup,
  listServiceProvidingGroupGridPrequalification,
  listServiceProvidingGroupGridSuspension,
  listServiceProvidingGroupMembership,
  listServiceProvidingGroupProductApplication,
  listServiceProvidingGroupProductSuspension,
} from "../generated-client";
import { Response, throwOnError } from "../util";

type SourceConfig<T> = {
  list: (options: {
    query: { id: string; embed?: string };
  }) => Promise<Response<T[]>>;
  embed?: string;
  // Name that identifies the record on its own.
  getName?: (record: T) => string | null | undefined;
  // Name of a related record, shown together with the resource label and id
  // when the record has no name of its own.
  getRelatedName?: (record: T) => string | null | undefined;
};

const defineSource = <T,>(config: SourceConfig<T>) => config;

// The lookup is keyed by resource name at runtime, so the record type is erased
// here. Type safety is kept per entry by defineSource.
const sourceConfig: Record<string, SourceConfig<any>> = {
  controllable_unit: defineSource<ControllableUnit>({
    list: listControllableUnit,
    getName: (r) => r.name,
  }),
  service_providing_group: defineSource<ServiceProvidingGroup>({
    list: listServiceProvidingGroup,
    getName: (r) => r.name,
  }),
  party: defineSource<Party>({
    list: listParty,
    getName: (r) => r.name,
  }),
  entity: defineSource<Entity>({
    list: listEntity,
    getName: (r) => r.name,
  }),
  accounting_point: defineSource<AccountingPoint>({
    list: listAccountingPoint,
    getName: (r) => r.business_id,
  }),
  service_providing_group_membership:
    defineSource<ServiceProvidingGroupMembership>({
      list: listServiceProvidingGroupMembership,
      embed: "service_providing_group,controllable_unit",
      getName: (r) =>
        r.service_providing_group?.name && r.controllable_unit?.name
          ? `${r.service_providing_group.name} - ${r.controllable_unit.name}`
          : undefined,
      getRelatedName: (r) =>
        r.service_providing_group?.name ?? r.controllable_unit?.name,
    }),
  service_providing_group_product_application:
    defineSource<ServiceProvidingGroupProductApplication>({
      list: listServiceProvidingGroupProductApplication,
      embed: "service_providing_group",
      getRelatedName: (r) => r.service_providing_group?.name,
    }),
  service_providing_group_grid_prequalification:
    defineSource<ServiceProvidingGroupGridPrequalification>({
      list: listServiceProvidingGroupGridPrequalification,
      embed: "service_providing_group",
      getRelatedName: (r) => r.service_providing_group?.name,
    }),
  service_providing_group_grid_suspension:
    defineSource<ServiceProvidingGroupGridSuspension>({
      list: listServiceProvidingGroupGridSuspension,
      embed: "service_providing_group",
      getRelatedName: (r) => r.service_providing_group?.name,
    }),
  service_providing_group_product_suspension:
    defineSource<ServiceProvidingGroupProductSuspension>({
      list: listServiceProvidingGroupProductSuspension,
      embed: "service_providing_group",
      getRelatedName: (r) => r.service_providing_group?.name,
    }),
  controllable_unit_suspension: defineSource<ControllableUnitSuspension>({
    list: listControllableUnitSuspension,
    embed: "controllable_unit",
    getRelatedName: (r) => r.controllable_unit?.name,
  }),
  controllable_unit_service_provider:
    defineSource<ControllableUnitServiceProvider>({
      list: listControllableUnitServiceProvider,
      embed: "controllable_unit,service_provider",
      getName: (r) =>
        r.controllable_unit?.name && r.service_provider?.name
          ? `${r.controllable_unit.name} - ${r.service_provider.name}`
          : undefined,
      getRelatedName: (r) =>
        r.controllable_unit?.name ?? r.service_provider?.name,
    }),
  service_provider_product_application:
    defineSource<ServiceProviderProductApplication>({
      list: listServiceProviderProductApplication,
      embed: "service_provider",
      getRelatedName: (r) => r.service_provider?.name,
    }),
  service_provider_product_suspension:
    defineSource<ServiceProviderProductSuspension>({
      list: listServiceProviderProductSuspension,
      embed: "service_provider",
      getRelatedName: (r) => r.service_provider?.name,
    }),
};

export const parseNoticeSource = (
  source?: string | null,
): { resource: string; id: number } | null => {
  if (!source) return null;
  const [, resource, rawId] = source.split("/");
  const id = Number(rawId);
  if (!resource || !Number.isInteger(id)) return null;
  return { resource, id };
};

const NoticeSourceText = ({
  resource,
  id,
}: {
  resource: string;
  id: number;
}) => {
  const translate = useTranslate();
  const config = sourceConfig[resource];
  const { data, isPending } = useQuery({
    queryKey: ["notice-source", resource, id],
    enabled: !!config,
    // The record is only used for a nicer display name, so a failed lookup
    // (e.g. no access to the resource) is not retried.
    retry: false,
    queryFn: async () => {
      const response = await config.list({
        query: { id: `eq.${id}`, ...(config.embed && { embed: config.embed }) },
      });
      return throwOnError(response)[0] ?? null;
    },
  });

  if (!config) return <>{`${resource} ${id}`}</>;
  if (isPending) return null;

  const label = translate(`text.notification.source.${resource}`);
  const name = data && config.getName?.(data);
  if (name) return <>{name}</>;

  const relatedName = data && config.getRelatedName?.(data);
  return <>{[relatedName, `${label} ${id}`].filter(Boolean).join(" - ")}</>;
};

export const NoticeSource = ({ label: _label }: { label?: string }) => {
  const record = useRecordContext()!;
  const parsed = parseNoticeSource(record.source);
  return (
    <BodyText size={"small"}>
      {parsed ? (
        <NoticeSourceText resource={parsed.resource} id={parsed.id} />
      ) : null}
    </BodyText>
  );
};
