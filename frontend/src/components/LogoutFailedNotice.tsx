import { useEffect } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { useNotify, useTranslate } from "ra-core";

// The BFF logout redirects here with `logout_failed` when it could not end the
// session of the user, who is then still logged in. This tells them, and
// removes the flag from the URL so that a reload does not show the message
// again.
export const LogoutFailedNotice = () => {
  const notify = useNotify();
  const translate = useTranslate();
  const location = useLocation();
  const navigate = useNavigate();

  useEffect(() => {
    const params = new URLSearchParams(location.search);
    if (!params.has("logout_failed")) return;

    notify(translate("text.user_dropdown_logout_failed"), { type: "error" });
    params.delete("logout_failed");
    navigate(
      { pathname: location.pathname, search: params.toString() },
      { replace: true },
    );
  }, [location, navigate, notify, translate]);

  return null;
};
