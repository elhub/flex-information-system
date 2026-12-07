import { useGetIdentity, usePermissions, useTranslate } from "ra-core";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  listPartyMembership,
  updatePartyMembershipSetting,
} from "../generated-client";
import { throwOnError } from "../util";
import {
  Alert,
  FormItem,
  Heading,
  Loader,
  Panel,
  Switch,
} from "../components/ui";
import { FlexIdentity } from "../auth";
import { Permissions } from "../auth/permissions";

const useOwnMembershipSetting = (identity: FlexIdentity | undefined) => {
  const partyId = identity?.partyID;
  const entityId = identity?.entityID;
  return useQuery({
    queryKey: ["party_membership_setting", { partyId, entityId }],
    queryFn: () =>
      listPartyMembership({
        query: {
          party_id: `eq.${partyId}`,
          entity_id: `eq.${entityId}`,
          embed: "setting",
        },
      })
        .then(throwOnError)
        .then((memberships) => memberships[0]?.setting ?? null),
    enabled: !!partyId && !!entityId,
  });
};

export const NotificationSettingsPage = () => {
  const translate = useTranslate();
  const queryClient = useQueryClient();
  const { permissions } = usePermissions<Permissions>();
  const { data: rawIdentity } = useGetIdentity();
  const identity = rawIdentity as FlexIdentity | undefined;
  const { data: setting, isPending, error } = useOwnMembershipSetting(identity);

  const canUpdate = !!permissions?.allow(
    "party_membership_setting.email_notifications",
    "update",
  );

  const {
    mutate,
    isPending: isUpdating,
    error: updateError,
  } = useMutation({
    mutationFn: (emailNotifications: boolean) =>
      updatePartyMembershipSetting({
        path: { id: setting!.id },
        body: { email_notifications: emailNotifications },
      }).then(throwOnError),
    onSuccess: () =>
      queryClient.invalidateQueries({ queryKey: ["party_membership_setting"] }),
  });

  return (
    <div className="flex flex-col gap-2 max-w-7xl w-full mx-auto">
      <div className="mb-4 flex flex-col gap-2">
        <Heading level={2} size="large">
          {translate("text.notification_settings.title")}
        </Heading>
        <p className="text-semantic-text-subtle">
          {translate("text.notification_settings.description", {
            party: identity?.partyName ?? "",
          })}
        </p>
      </div>
      <Panel border className="flex flex-col gap-5">
        {isPending ? (
          <Loader size="medium" />
        ) : error || !setting ? (
          <Alert variant="error">
            {translate("text.notification_settings.load_error")}
          </Alert>
        ) : (
          <>
            {updateError && (
              <Alert variant="error">
                {updateError instanceof Error
                  ? updateError.message
                  : translate("text.notification_settings.update_error")}
              </Alert>
            )}
            <FormItem id="party-membership-setting-email-notifications">
              <Switch
                size="small"
                position="right"
                checked={setting.email_notifications}
                disabled={!canUpdate || isUpdating}
                onChange={(e) => mutate(e.target.checked)}
              >
                {translate("text.notification_settings.email_notifications")}
              </Switch>
            </FormItem>
          </>
        )}
      </Panel>
    </div>
  );
};
