import { ComponentType, JSX } from "react";
import { Edit, Create, Resource } from "react-admin";
import { useNavigate } from "react-router-dom";
import { Permissions, PermissionTarget } from "../auth/permissions";

// Registers the show page of `${name}_history` at /${name}_history/:id/show
export const createHistoryShowResource = (
  permissions: Permissions,
  name: string,
  show: ComponentType,
): JSX.Element[] => {
  const historyName = `${name}_history`;
  if (!permissions.allow(historyName as PermissionTarget, "read")) return [];
  return [<Resource key={historyName} name={historyName} show={show} />];
};

// Wrapper on Edit to redirect to previous page on submit
// (the redirect property of Edit does not have access to hooks)
export const EditRedirectPreviousPage = (props: any) => {
  const navigate = useNavigate();

  return (
    <Edit
      actions={false} // disable potential Show button
      mutationMode="pessimistic"
      mutationOptions={{ onSuccess: () => navigate(-1) }}
    >
      {props.children}
    </Edit>
  );
};

// Wrapper on Create to redirect to previous page on submit
// (the redirect property of Create does not have access to hooks)
export const CreateRedirectPreviousPage = (props: any) => {
  const navigate = useNavigate();

  return (
    <Create mutationOptions={{ onSuccess: () => navigate(-1) }}>
      {props.children}
    </Create>
  );
};
