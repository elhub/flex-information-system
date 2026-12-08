import React, { ReactNode, useMemo, useState } from "react";
import { useTranslate } from "ra-core";
import { BodyText, Table, type SortState } from "./ui";
import { Tooltip } from "../components/ui";
import { IconInformationCircleOutlined } from "@elhub/ds-icons";

export type ColumnOf<TList extends unknown[] | undefined> = Column<
  NonNullable<TList>[number]
>;

export type Column<T> = {
  key: keyof T;
  header: ReactNode;
  headerTooltip?: string;
  render?: (value: T[keyof T], row: T) => ReactNode;
  // makes the header sortable; sorts by the cell value unless `sortValue` is given
  sortable?: boolean;
  sortType?: SortType;
  sortValue?: (row: T) => SortValue;
};

type SortType = "string" | "number" | "date";
type SortValue = number | string | undefined;

const toSortValue = (value: unknown, sortType?: SortType): SortValue => {
  if (value === null || value === undefined || value === "") return undefined;
  if (sortType === "date") {
    const time = new Date(String(value)).getTime();
    return Number.isNaN(time) ? undefined : time;
  }
  if (sortType === "number" || typeof value === "number") return Number(value);
  return String(value);
};

// rows without a value always go last, regardless of direction
function sortRows<T>(data: T[], columns: Column<T>[], sort?: SortState): T[] {
  const column = columns.find(
    (col) => sort && String(col.key) === String(sort.orderBy),
  );
  if (!sort || !column?.sortable) return data;
  const factor = sort.direction === "ascending" ? 1 : -1;

  const values = data.map((row) => ({
    row,
    value: column.sortValue
      ? column.sortValue(row)
      : toSortValue(row[column.key], column.sortType),
  }));
  const withValue = values
    .filter((v) => v.value !== undefined)
    .sort((a, b) =>
      typeof a.value === "number" && typeof b.value === "number"
        ? factor * (a.value - b.value)
        : factor * String(a.value).localeCompare(String(b.value)),
    );
  const withoutValue = values.filter((v) => v.value === undefined);
  return [...withValue, ...withoutValue].map((v) => v.row);
}

type SimpleTableProps<T extends { id?: string | number }> = {
  columns: Column<T>[];
  data: T[];
  size?: "medium" | "small";
  empty?: ReactNode | null;
  action?: { render: (row: T) => ReactNode; header?: string };
  rowActions?: (row: T) => ReactNode;
  expandPanel?: (row: T) => ReactNode;
  onExpand?: (row: T, isOpen: boolean) => void;
  checkbox?: { render: (row: T) => ReactNode; header?: ReactNode };
  rowKey?: (row: T) => string | number;
  className?: string;
  rowClick?: (record: T) => void;
  loading?: boolean;
  loadingRows?: number;
  // initial sort only; the user changes it from the column headers
  defaultSort?: SortState;
};

export const SimpleTable = <T extends { id?: string | number }>({
  columns,
  data,
  size,
  empty,
  action,
  rowActions,
  expandPanel,
  onExpand,
  checkbox,
  className,
  rowKey,
  rowClick,
  loading,
  loadingRows = 5,
  defaultSort,
}: SimpleTableProps<T>) => {
  const translate = useTranslate();
  const [sort, setSort] = useState<SortState | undefined>(defaultSort);
  const sortedData = useMemo(
    () => sortRows(data, columns, sort),
    [data, columns, sort],
  );
  const hasRowClick = rowClick !== undefined;
  const handleRowClick = (
    e: React.MouseEvent<HTMLTableRowElement>,
    record: T,
  ) => {
    if (!rowClick) return;
    const target = e.target as HTMLElement;
    // We don't want to navigate if the target is a button or a link, or a modal
    // overlay, because it's handled by the button or link itself.
    if (target.closest("button, a, .eds-modal__overlay")) {
      return;
    }

    rowClick(record);
  };

  if (!data.length && !loading) {
    if (empty === null) return null;
    const content =
      empty === undefined ? translate("text.simple_table.no_results") : empty;
    return typeof content === "string" ? (
      <BodyText>{content}</BodyText>
    ) : (
      <>{content}</>
    );
  }

  const hasAnyAction =
    rowActions != null && (loading || data.some((r) => rowActions(r) != null));
  const columnCount =
    columns.length +
    (expandPanel ? 1 : 0) +
    (checkbox ? 1 : 0) +
    (action ? 1 : 0) +
    (hasAnyAction ? 1 : 0);

  return (
    <Table
      className={className}
      size={size}
      aria-busy={loading || undefined}
      sort={sort}
      onSortChange={setSort}
    >
      <Table.Header>
        <Table.Row>
          {expandPanel && <Table.ColumnHeader style={{ width: "1px" }} />}
          {checkbox && (
            <Table.ColumnHeader scope="col">
              {checkbox.header ?? ""}
            </Table.ColumnHeader>
          )}
          {columns.map((col) => (
            <Table.ColumnHeader
              key={String(col.key)}
              scope="col"
              className="break-normal"
              sortable={col.sortable}
              sortKey={col.sortable ? String(col.key) : undefined}
              sortType={col.sortable ? col.sortType : undefined}
            >
              {col.headerTooltip ? (
                <div className={"flex items-center gap-1"}>
                  <BodyText size="small" weight="bold">
                    {col.header}
                  </BodyText>
                  <Tooltip content={col.headerTooltip}>
                    <span>
                      <IconInformationCircleOutlined />
                    </span>
                  </Tooltip>
                </div>
              ) : (
                <>{col.header}</>
              )}
            </Table.ColumnHeader>
          ))}
          {action && (
            <Table.ColumnHeader
              scope="col"
              aria-label={action.header ?? "Actions"}
            >
              {action.header ?? ""}
            </Table.ColumnHeader>
          )}
          {hasAnyAction && (
            <Table.ColumnHeader style={{ width: "1px" }} aria-label="Actions" />
          )}
        </Table.Row>
      </Table.Header>
      {loading ? (
        <Table.Skeleton rows={loadingRows} columns={columnCount} />
      ) : (
        <Table.Body>
          {sortedData.map((row, i) => {
            const key = rowKey ? rowKey(row) : String(row.id ?? i);
            const cells = (
              <>
                {checkbox && (
                  <Table.DataCell>{checkbox.render(row)}</Table.DataCell>
                )}
                {columns.map((col) => (
                  <Table.DataCell key={String(col.key)}>
                    {col.render
                      ? col.render(row[col.key], row)
                      : String(row[col.key] ?? "")}
                  </Table.DataCell>
                ))}
                {action && (
                  <Table.DataCell>{action.render(row)}</Table.DataCell>
                )}
                {hasAnyAction && (
                  <Table.DataCell>{rowActions!(row)}</Table.DataCell>
                )}
              </>
            );
            return expandPanel ? (
              <Table.ExpandableRow
                key={key}
                style={hasRowClick ? { cursor: "pointer" } : undefined}
                content={expandPanel(row)}
                onOpenChange={(isOpen: boolean) => onExpand?.(row, isOpen)}
              >
                {cells}
              </Table.ExpandableRow>
            ) : (
              <Table.Row
                key={key}
                onClick={(e) => handleRowClick(e, row)}
                className={rowClick ? "cursor-pointer" : undefined}
              >
                {cells}
              </Table.Row>
            );
          })}
        </Table.Body>
      )}
    </Table>
  );
};
