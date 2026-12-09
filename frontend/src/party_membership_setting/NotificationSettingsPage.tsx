import { useGetIdentity, usePermissions, useTranslate } from "ra-core";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  listPartyMembership,
  updatePartyMembershipSetting,
} from "../generated-client";
import { throwOnError } from "../util";
import { Alert, Heading, Panel, Switch } from "../components/ui";
import { ColumnOf, SimpleTable } from "../components/SimpleTable";
import { FlexIdentity } from "../auth";
import { Permissions } from "../auth/permissions";

const useOwnMemberships = (entityId: number | undefined) =>
  useQuery({
    queryKey: ["party_membership_setting", { entityId }],
    queryFn: () =>
      listPartyMembership({
        query: {
          entity_id: `eq.${entityId}`,
          embed: "party,setting",
          order: "id.asc",
        },
      }).then(throwOnError),
    enabled: !!entityId,
  });

export const NotificationSettingsPage = () => {
  const translate = useTranslate();
  const queryClient = useQueryClient();
  const { permissions } = usePermissions<Permissions>();
  const { data: rawIdentity } = useGetIdentity();
  const identity = rawIdentity as FlexIdentity | undefined;
  const { data, isLoading, error } = useOwnMemberships(identity?.entityID);

  const canUpdate = !!permissions?.allow(
    "party_membership_setting.email_notifications_enabled",
    "update",
  );

  const {
    mutate,
    isPending: isUpdating,
    variables,
    error: updateError,
  } = useMutation({
    mutationFn: ({
      settingId,
      enabled,
    }: {
      settingId: number;
      enabled: boolean;
    }) =>
      updatePartyMembershipSetting({
        path: { id: settingId },
        body: { email_notifications_enabled: enabled },
      }).then(throwOnError),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ["party_membership_setting"] }),
  });

  const columns: ColumnOf<typeof data>[] = [
    {
      key: "party",
      header: translate("field.party_membership.party_id"),
      render: (_, row) => row.party?.name ?? row.party_id,
    },
    {
      key: "party_id",
      header: translate("field.party.type"),
      render: (_, row) =>
        row.party?.type ? translate(`enum.party.type.${row.party.type}`) : "",
    },
    {
      key: "setting",
      header: translate(
        "field.party_membership_setting.email_notifications_enabled",
      ),
      render: (_, row) =>
        row.setting ? (
          <Switch
            size="small"
            aria-label={translate(
              "text.notification_settings.email_notifications",
            )}
            checked={row.setting.email_notifications_enabled}
            disabled={
              !canUpdate ||
              (isUpdating && variables?.settingId === row.setting.id)
            }
            onChange={(e) =>
              mutate({ settingId: row.setting!.id, enabled: e.target.checked })
            }
          />
        ) : null,
    },
  ];

  return (
    <div className="flex flex-col gap-2 max-w-7xl w-full mx-auto">
      <div className="mb-4 flex flex-col gap-2">
        <Heading level={2} size="large">
          {translate("text.notification_settings.title")}
        </Heading>
        <p className="text-semantic-text-subtle">
          {translate("text.notification_settings.description")}
        </p>
      </div>
      <Panel border className="flex flex-col gap-5">
        {updateError && (
          <Alert variant="error">
            {updateError instanceof Error
              ? updateError.message
              : translate("text.notification_settings.update_error")}
          </Alert>
        )}
        <SimpleTable
          data={data ?? []}
          columns={columns}
          rowKey={(row) => row.id}
          loading={isLoading}
          empty={
            error
              ? translate("text.notification_settings.load_error")
              : translate("text.notification_settings.no_memberships")
          }
          className="w-full"
        />
      </Panel>
    </div>
  );
};
