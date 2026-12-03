import { ComponentType, JSX } from "react";
import { Edit, Create, Resource } from "react-admin";
import { useNavigate } from "react-router-dom";
import { Permissions, PermissionTarget } from "../auth/permissions";

type HistoryPages = { list?: ComponentType; show?: ComponentType };

// Registers `${name}_history` with its list page at /${name}_history
// (filtered by query params, e.g. ?${name}_id=5) and its show page at
// /${name}_history/:id/show
export const createHistoryResource = (
  permissions: Permissions,
  name: string,
  { list, show }: HistoryPages,
): JSX.Element[] => {
  const historyName = `${name}_history`;
  if (!permissions.allow(historyName as PermissionTarget, "read")) return [];
  return [
    <Resource key={historyName} name={historyName} list={list} show={show} />,
  ];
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
