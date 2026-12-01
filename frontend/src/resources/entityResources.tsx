import { Resource, Create, ResourceContextProvider } from "react-admin";
import { Route } from "react-router-dom";
import { JSX } from "react";
import { EditRedirectPreviousPage } from "./shared";
import { Permissions } from "../auth/permissions";
import { EntityList } from "../entity/EntityList";
import { EntityShow } from "../entity/EntityShow";
import { EntityInput } from "../entity/EntityInput";
import { EntityClientInput } from "../entity/client/EntityClientInput";

export const createEntityResources = (permissions: Permissions) => {
  // Permission checks
  const canRead = permissions.allow("entity", "read");
  const canCreate = permissions.allow("entity", "create");
  const canUpdate = permissions.allow("entity", "update");
  const resources: JSX.Element[] = [];

  if (!canRead) return resources;

  resources.push(
    <Resource
      key="entity"
      name="entity"
      list={EntityList}
      show={EntityShow}
      create={
        canCreate ? (
          <Create redirect="list">
            <EntityInput />
          </Create>
        ) : (
          (null as any)
        )
      }
      edit={
        canUpdate ? (
          <EditRedirectPreviousPage>
            <EntityInput />
          </EditRedirectPreviousPage>
        ) : (
          (null as any)
        )
      }
      recordRepresentation="name"
    >
      {/* client subresource */}
      {/* list is part of ENT show page */}
      <Route
        path=":entity_id/client/create"
        element={
          <ResourceContextProvider value="entity_client">
            <Create
              redirect={(_: any, _id: any, record: any) =>
                `entity/${record.entity_id}/show?tab=client`
              }
            >
              <EntityClientInput />
            </Create>
          </ResourceContextProvider>
        }
      />
    </Resource>,
  );

  if (permissions.allow("entity_client", "read")) {
    resources.push(
      <Resource
        key="entity_client"
        name="entity_client"
        edit={
          permissions.allow("entity_client", "update") ? (
            <EditRedirectPreviousPage>
              <EntityClientInput />
            </EditRedirectPreviousPage>
          ) : undefined
        }
      />,
    );
  }

  return resources;
};
