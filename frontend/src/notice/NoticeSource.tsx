import { useQueries } from "@tanstack/react-query";
import { useTranslate } from "react-admin";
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
  Notice,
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

// Source ids to fetch, grouped by resource, so each resource is fetched once.
const groupSourceIds = (notices: { source?: string }[]) => {
  const groups = new Map<string, Set<number>>();
  for (const notice of notices) {
    const parsed = parseNoticeSource(notice.source);
    if (!parsed || !sourceConfig[parsed.resource]) continue;
    const ids = groups.get(parsed.resource) ?? new Set<number>();
    groups.set(parsed.resource, ids.add(parsed.id));
  }
  return [...groups].map(([resource, ids]) => ({
    resource,
    ids: [...ids].sort((a, b) => a - b),
  }));
};

type NoticeSourceInput = Pick<Notice, "source" | "data">;

// Fetches the sources of all given notices at once, and returns a function
// giving the display text of a notice source (null while it is loading).
export const useNoticeSourceText = (notices: NoticeSourceInput[]) => {
  const translate = useTranslate();
  const groups = groupSourceIds(notices);

  const results = useQueries({
    queries: groups.map(({ resource, ids }) => ({
      queryKey: ["notice-source", resource, ids],
      // The records are only used for nicer display names, so a failed lookup
      // (e.g. no access to the resource) is not retried.
      retry: false,
      queryFn: async () => {
        const config = sourceConfig[resource];
        const response = await config.list({
          query: {
            id: `in.(${ids.join(",")})`,
            ...(config.embed && { embed: config.embed }),
          },
        });
        return throwOnError(response);
      },
    })),
  });

  return ({ source, data }: NoticeSourceInput) => {
    const parsed = parseNoticeSource(source);
    // A missing party has no source record yet, so show the name from the data.
    if (!parsed) {
      return data?.kind === "notice.data.party.missing"
        ? (data.party?.name ?? null)
        : null;
    }
    const { resource, id } = parsed;
    const config = sourceConfig[resource];
    if (!config) return `${resource} ${id}`;

    const result = results[groups.findIndex((g) => g.resource === resource)];
    if (result.isPending) return null;

    const record = result.data?.find((r) => r.id === id);
    const name = record && config.getName?.(record);
    if (name) return name;

    const relatedName = record && config.getRelatedName?.(record);
    const label = translate(`text.notification.source.${resource}`);
    return [relatedName, `${label} ${id}`].filter(Boolean).join(" - ");
  };
};
