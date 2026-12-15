import { useGetIdentity, useTranslate } from "ra-core";
import { ResourceListLayout } from "../components/list/ResourceListLayout";
import type { ListColumn, ListFilterDef } from "../components/list/types";
import { StatusBadge } from "../components/StatusBadge";
import { BodyText } from "../components/ui";
import { usePartyOptions } from "../hooks/partyOptions";
import type { Notice } from "../generated-client";
import { noticeStatusVariantMap } from "./noticeStatus";
import { tooltips } from "../tooltip/tooltips";
import noticeTypes from "./noticeTypes";
import { useNoticeSourceText } from "./NoticeSource";
import { useNoticeList } from "./useNoticeList";

export const NoticeList = () => {
  const translate = useTranslate();
  const { data: identity } = useGetIdentity();
  const { list } = useNoticeList();
  const sourceText = useNoticeSourceText(list.rows);

  const isFiso =
    identity?.role === "flex_flexibility_information_system_operator";
  const parties = usePartyOptions(
    [
      "system_operator",
      "service_provider",
      "flexibility_information_system_operator",
    ],
    isFiso,
    true,
  );

  const filters: ListFilterDef[] = [
    ...(isFiso
      ? [
          {
            type: "singleselect" as const,
            source: "party_id",
            className: "w-[24rem]",
            label: translate("field.notice.party_id"),
            tooltip: tooltips["notice.party_id"],
            options: parties.data ?? [],
          },
        ]
      : []),
    {
      type: "singleselect",
      source: "type",
      className: "w-[24rem]",
      label: translate("field.notice.type"),
      tooltip: tooltips["notice.type"],
      options: noticeTypes.map((nt) => ({ value: nt.id, label: nt.label })),
    },
    {
      type: "multiselect",
      source: "status@in",
      label: translate("field.notice.status"),
      options: Object.keys(noticeStatusVariantMap).map((value) => ({
        value,
        label: translate(`enum.notice.status.${value}`),
      })),
    },
  ];

  const columns: ListColumn<Notice>[] = [
    {
      header: translate("field.notice.id"),
      sortField: "id",
      sortType: "number",
      render: (notice) => <BodyText size="small">{notice.id}</BodyText>,
    },
    {
      header: translate("field.notice.party_id"),
      render: (notice) => (
        <BodyText size="small">
          {notice.party?.name ?? notice.party_id}
        </BodyText>
      ),
    },
    {
      header: translate("field.notice.type"),
      render: (notice) => (
        <BodyText size="small">
          {noticeTypes.find((nt) => nt.id === notice.type)?.label ??
            notice.type}
        </BodyText>
      ),
    },
    {
      header: translate("text.notice_resource"),
      render: (notice) => (
        <BodyText size="small">{sourceText(notice.source)}</BodyText>
      ),
    },
    {
      header: translate("field.notice.status"),
      sortField: "status",
      render: (notice) => {
        const variant = noticeStatusVariantMap[notice.status];
        return variant ? (
          <StatusBadge
            status={variant.status}
            icon={variant.icon}
            label={translate(`enum.notice.status.${notice.status}`)}
          />
        ) : null;
      },
    },
  ];

  return (
    <ResourceListLayout
      title={translate("text.header_nav_notices")}
      list={list}
      columns={columns}
      filters={filters}
      rowLink={(notice) => `/notice/${notice.id}/show`}
    />
  );
};
