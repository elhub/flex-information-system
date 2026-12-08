import { BodyText, Button, Dropdown, Loader } from "../ui";
import {
  IconBean,
  IconAlarmBell,
  IconBuilding,
  IconChevronDown,
  IconExternal,
  IconQuestionCircle,
  IconUser,
  IconViewOff,
} from "@elhub/ds-icons";
import {
  getStorage,
  useDataProvider,
  useGetIdentity,
  usePermissions,
  useRedirect,
  useTranslate,
} from "ra-core";
import {
  authURL,
  userGuideCreateUsersURL,
  userGuideURL,
} from "../../httpConfig";
import { FlexIdentity, sessionInfoKey } from "../../auth";
import { Permissions } from "../../auth/permissions";

const UserDropdown = () => {
  const { data: rawIdentity, isLoading } = useGetIdentity();
  const identity = rawIdentity as FlexIdentity | undefined;
  const redirect = useRedirect();
  const translate = useTranslate();
  const dataProvider = useDataProvider();
  const { permissions } = usePermissions<Permissions>();

  if (isLoading) {
    return <Loader size="small" />;
  }

  const roleLabel =
    identity?.role === "flex_entity"
      ? translate("text.entity_role")
      : translate(`enum.party.role.${identity?.role}`);

  const handleAssumeParty = () => {
    redirect("/login/assumeParty");
  };

  const handleMe = () => {
    redirect(`/entity/${identity?.entityID}/show`);
  };

  const handleParty = async () => {
    if (!identity?.partyID) return;
    if (identity.role === "flex_organisation") {
      try {
        const { data: party } = await dataProvider.getOne("party", {
          id: identity.partyID,
        });
        redirect(`/entity/${party.entity_id}/show`);
      } catch {
        redirect(`/party/${identity.partyID}/show`);
      }
      return;
    }
    redirect(`/party/${identity.partyID}/show`);
  };

  const handleNotificationSettings = () => {
    redirect("/notification-settings");
  };

  const handleLogout = () => {
    getStorage().removeItem(sessionInfoKey);
    redirect(`${authURL}/logout`);
  };

  const dropDownPartyItems = [
    ...(identity?.partyID
      ? [
          {
            label:
              identity?.partyName ?? translate("text.user_dropdown_my_party"),
            icon: IconBuilding,
            onClick: handleParty,
          },
        ]
      : []),
    {
      label: identity?.partyID
        ? translate("text.user_dropdown_assume_another_party")
        : translate("text.user_dropdown_assume_party"),
      icon: IconBean,
      onClick: handleAssumeParty,
    },
  ];
  const dropDownEntityItems = [
    ...(!identity?.partyID &&
    permissions?.allow("party_membership_setting", "read")
      ? [
          {
            label: translate("text.user_dropdown_notification_settings"),
            icon: IconAlarmBell,
            onClick: handleNotificationSettings,
          },
        ]
      : []),
    {
      label: identity?.entityName ?? translate("text.user_dropdown_my_entity"),
      icon: IconUser,
      onClick: handleMe,
    },
    {
      label: translate("text.user_dropdown_logout"),
      icon: IconViewOff,
      onClick: handleLogout,
    },
  ];

  const helpItems = [
    ...(userGuideURL
      ? [
          {
            label: translate("text.user_dropdown_user_guide"),
            icon: IconQuestionCircle,
            href: userGuideURL,
          },
        ]
      : []),
    ...(userGuideCreateUsersURL && identity?.role === "flex_organisation"
      ? [
          {
            label: translate("text.user_dropdown_create_user_guide"),
            icon: IconQuestionCircle,
            href: userGuideCreateUsersURL,
          },
        ]
      : []),
  ];

  return (
    <Dropdown>
      <Button
        icon={IconChevronDown}
        iconPosition="right"
        variant="invisible"
        as={Dropdown.Toggle}
        size="medium"
        className="text-semantic-background"
      >
        <div className="flex flex-row gap-2 items-center">
          <IconUser />
          <BodyText weight="bold">
            {identity?.fullName ?? translate("text.user_dropdown_user")}
          </BodyText>
        </div>
      </Button>
      <Dropdown.Menu arrow placement="bottom">
        <Dropdown.Menu.GroupedList.Heading>
          <BodyText weight="bold">{roleLabel}</BodyText>
        </Dropdown.Menu.GroupedList.Heading>
        <Dropdown.Menu.Divider />
        <Dropdown.Menu.GroupedList>
          {dropDownPartyItems.map((item, index) => {
            const Icon = item.icon;
            return (
              <Dropdown.Menu.GroupedList.Item
                key={index}
                className="flex gap-2 center"
                onClick={item.onClick}
              >
                <Icon />
                <BodyText>{item.label}</BodyText>
              </Dropdown.Menu.GroupedList.Item>
            );
          })}
        </Dropdown.Menu.GroupedList>
        <Dropdown.Menu.Divider />
        <Dropdown.Menu.GroupedList>
          {dropDownEntityItems.map((item, index) => {
            const Icon = item.icon;
            return (
              <Dropdown.Menu.GroupedList.Item
                key={index}
                className="flex gap-2 center"
                onClick={item.onClick}
              >
                <Icon />
                <BodyText>{item.label}</BodyText>
              </Dropdown.Menu.GroupedList.Item>
            );
          })}
        </Dropdown.Menu.GroupedList>
        {helpItems.length > 0 && (
          <>
            <Dropdown.Menu.Divider />
            <Dropdown.Menu.GroupedList>
              {helpItems.map((item, index) => {
                const Icon = item.icon;
                return (
                  <Dropdown.Menu.GroupedList.Item
                    key={index}
                    as="a"
                    href={item.href}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="flex gap-2 center no-underline"
                  >
                    <Icon />
                    <BodyText>{item.label}</BodyText>
                    <IconExternal size="small" />
                  </Dropdown.Menu.GroupedList.Item>
                );
              })}
            </Dropdown.Menu.GroupedList>
          </>
        )}
      </Dropdown.Menu>
    </Dropdown>
  );
};

export default UserDropdown;
