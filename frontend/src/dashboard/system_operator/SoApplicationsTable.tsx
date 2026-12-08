import { useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { useTranslate } from "ra-core";
import { useTranslateEnum } from "../../intl/intl";
import { EnumLabel } from "../../intl/enum-labels";
import { SimpleTable, Column } from "../../components/SimpleTable";
import {
  ENUM_KEY_PREFIX,
  getDescriptionEnumLabel,
  getStatusVariant,
} from "../shared/dashboardTableUtils";
import { DashboardItem } from "../hooks/useDashboardApplications";
import { toDateTimeString } from "../../util";
import { StatusBadge } from "../../components/StatusBadge";
import { ToggleGroup } from "../../components/ui";

type Props = {
  label?: string;
  timestampLabel?: string;
  items: DashboardItem[];
  empty?: string | null;
  // adds the "complete at" and "deadline" columns (SPG product applications)
  showDeadlineColumns?: boolean;
};

// statuses sort in workflow order, unknown statuses last
const STATUS_ORDER = [
  "requested",
  "in_progress",
  "communication_test",
  "prequalification",
];

const statusRank = (status: string) => {
  const index = STATUS_ORDER.indexOf(status);
  return index === -1 ? STATUS_ORDER.length : index;
};

export const SOApplicationsTable = ({
  label,
  timestampLabel,
  items,
  empty,
  showDeadlineColumns,
}: Props) => {
  const navigate = useNavigate();
  const translateEnum = useTranslateEnum();
  const translate = useTranslate();
  // statuses present in this table, in workflow order
  const statusOptions = useMemo(
    () =>
      [...new Set(items.map((item) => item.status))].sort(
        (a, b) => statusRank(a) - statusRank(b),
      ),
    [items],
  );
  // track deselected (not selected) statuses, so new ones show by default
  const [hiddenStatuses, setHiddenStatuses] = useState<string[]>([]);
  const visibleStatuses = statusOptions.filter(
    (status) => !hiddenStatuses.includes(status),
  );
  const filteredItems = useMemo(
    () => items.filter((item) => !hiddenStatuses.includes(item.status)),
    [items, hiddenStatuses],
  );

  const columns: Column<DashboardItem>[] = [
    {
      key: "label",
      header: label ?? translate("text.dashboard.application"),
      render: (_, row) => (
        <div>
          <div className="font-medium text-semantic-text">{row.label}</div>
          {row.secondaryLabel && (
            <div className="text-xs text-semantic-text-subtle mt-0.5">
              {row.secondaryLabel}
            </div>
          )}
        </div>
      ),
    },
    {
      key: "serviceProvider",
      header: <span className="hidden sm:inline">Service provider</span>,
      render: (value) => (
        <span className="hidden sm:inline">{String(value ?? "")}</span>
      ),
    },
    {
      key: "status",
      header: "Status",
      sortable: true,
      sortValue: (row) => {
        const index = STATUS_ORDER.indexOf(row.status);
        return index === -1 ? undefined : index;
      },
      render: (_, row) => {
        const variant = getStatusVariant(row.kind, row.status);
        const tooltipLabel = getDescriptionEnumLabel(row.kind, row.status);
        const statusBadgeProperties = {
          label: translateEnum(
            `${ENUM_KEY_PREFIX[row.kind]}.${row.status}` as EnumLabel,
          ),
          status: variant.status,
          icon: variant.icon,
          tooltip: tooltipLabel ? translateEnum(tooltipLabel) : undefined,
        };
        return <StatusBadge {...statusBadgeProperties}></StatusBadge>;
      },
    },
    ...(timestampLabel
      ? [
          {
            key: "timestamp" as const,
            header: timestampLabel,
            sortable: true,
            sortType: "date" as const,
            render: (value: string | undefined) => toDateTimeString(value),
          },
        ]
      : []),
    ...(showDeadlineColumns
      ? [
          {
            key: "completeAt" as const,
            header: translate(
              "field.service_providing_group_product_application.complete_at",
            ),
            sortable: true,
            sortType: "date" as const,
            render: (value: string | undefined) => toDateTimeString(value),
          },
          {
            key: "deadline" as const,
            header: translate("text.dashboard.deadline"),
            sortable: true,
            sortType: "date" as const,
            render: (value: string | undefined) => toDateTimeString(value),
          },
        ]
      : []),
  ];

  // the kind is the same for all rows of a table, so take it from the first
  const statusLabel = (status: string) =>
    items.length
      ? translateEnum(
          `${ENUM_KEY_PREFIX[items[0].kind]}.${status}` as EnumLabel,
        )
      : status;

  return (
    <div className="flex flex-col gap-2">
      {statusOptions.length > 1 && (
        <ToggleGroup
          type="multiple"
          value={visibleStatuses}
          defaultValue={visibleStatuses}
          onChange={(value) =>
            setHiddenStatuses(
              statusOptions.filter((status) => !(value ?? []).includes(status)),
            )
          }
        >
          {statusOptions.map((status) => (
            <ToggleGroup.Item key={status} value={status}>
              {statusLabel(status)}
            </ToggleGroup.Item>
          ))}
        </ToggleGroup>
      )}
      <SimpleTable
        columns={columns}
        data={filteredItems}
        // oldest first by default, so the table reads as a queue
        defaultSort={{ orderBy: "timestamp", direction: "ascending" }}
        // when the filter hides every row, show the default "no results" text
        empty={items.length > 0 ? undefined : empty}
        className="w-full"
        rowClick={(item) => navigate(item.route)}
      />
    </div>
  );
};
