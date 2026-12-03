import { Resource, Create } from "react-admin";
import { JSX } from "react";
import { EditRedirectPreviousPage, createHistoryResource } from "./shared";
import { Permissions } from "../auth/permissions";
import { PartyList } from "../party/PartyList";
import { PartyShow } from "../party/show/PartyShow";
import { PartyInput } from "../party/PartyInput";
import { PartyHistoryList } from "../party/PartyHistoryList";
import { PartyMembershipInput } from "../party/membership/PartyMembershipInput";
import { PartyMembershipHistoryList } from "../party/membership/PartyMembershipHistoryList";

export const createPartyResources = (permissions: Permissions) => {
  // Permission checks
  const canRead = permissions.allow("party", "read");
  const canCreate = permissions.allow("party", "create");
  const canUpdate = permissions.allow("party", "update");
  const resources: JSX.Element[] = [];

  if (!canRead) return resources;

  resources.push(
    <Resource
      key="party"
      name="party"
      list={PartyList}
      show={PartyShow}
      edit={
        canUpdate ? (
          <EditRedirectPreviousPage>
            <PartyInput />
          </EditRedirectPreviousPage>
        ) : undefined
      }
      create={
        canCreate ? (
          <Create redirect="list">
            <PartyInput />
          </Create>
        ) : undefined
      }
      recordRepresentation="name"
    />,
  );

  if (permissions.allow("party_membership", "read")) {
    resources.push(
      <Resource
        key="party_membership"
        name="party_membership"
        edit={
          permissions.allow("party_membership", "update") ? (
            <EditRedirectPreviousPage>
              <PartyMembershipInput />
            </EditRedirectPreviousPage>
          ) : undefined
        }
        create={
          permissions.allow("party_membership", "create") ? (
            <Create
              redirect={(_: any, _id: any, record: any) =>
                `party/${record.party_id}/show`
              }
            >
              <PartyMembershipInput />
            </Create>
          ) : undefined
        }
      />,
    );
  }

  resources.push(
    ...createHistoryResource(permissions, "party", {
      list: PartyHistoryList,
      show: PartyShow,
    }),
    ...createHistoryResource(permissions, "party_membership", {
      list: PartyMembershipHistoryList,
    }),
  );

  return resources;
};
