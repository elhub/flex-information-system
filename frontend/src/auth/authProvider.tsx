import { AuthProvider, getStorage, HttpError, UserIdentity } from "react-admin";
import { QueryClient } from "@tanstack/react-query";
import permissions from "./permissions";
import { authURL } from "../httpConfig";
import {
  fetchJsonWithRefresh,
  isNotAcceptableError,
  isReadMethod,
} from "./refresh";
import { sessionInfoKey } from "./sessionInfo";
import type { PartyRole } from "../generated-client/types.gen";

import anonymous_avatar from "./avatars/ANO.png";
import balance_responsible_party_avatar from "./avatars/BRP.png";
import end_user_avatar from "./avatars/EU.png";
import energy_supplier_avatar from "./avatars/ES.png";
import entity_avatar from "./avatars/ENT.png";
import flexibility_information_system_operator_avatar from "./avatars/FISO.png";
import market_operator_avatar from "./avatars/MO.png";
import organisation_avatar from "./avatars/ORG.png";
import service_provider_avatar from "./avatars/SP.png";
import system_operator_avatar from "./avatars/SO.png";
import third_party_avatar from "./avatars/TP.png";

const toDataURL = (url: string) =>
  fetch(url)
    .then((response) => response.blob())
    .then(
      (blob) =>
        new Promise((resolve, reject) => {
          const reader = new FileReader();
          reader.onloadend = () => resolve(reader.result);
          reader.onerror = reject;
          reader.readAsDataURL(blob);
        }),
    );

const roleAvatars: any = {
  flex_anonymous: anonymous_avatar,
  flex_balance_responsible_party: balance_responsible_party_avatar,
  flex_energy_supplier: energy_supplier_avatar,
  flex_end_user: end_user_avatar,
  flex_entity: entity_avatar,
  flex_flexibility_information_system_operator:
    flexibility_information_system_operator_avatar,
  flex_market_operator: market_operator_avatar,
  flex_organisation: organisation_avatar,
  flex_service_provider: service_provider_avatar,
  flex_system_operator: system_operator_avatar,
  flex_third_party: third_party_avatar,
};

export { sessionInfoKey };

interface FlexIdentityBase extends UserIdentity {
  id: string;
  entityID: number;
  entityName: string;
  fullName: string;
  avatar: string;
}

// Identity where a party has been assumed (all PartyRole roles).
export interface FlexPartyIdentity extends FlexIdentityBase {
  role: PartyRole;
  partyID: number;
  partyName?: string;
}

// Identity without an assumed party (entity-level or anonymous access).
interface FlexEntityIdentity extends FlexIdentityBase {
  role: "flex_anonymous" | "flex_entity";
  partyID?: never;
  partyName?: never;
}

export type FlexIdentity = FlexPartyIdentity | FlexEntityIdentity;

// The dashboard only runs list queries, so it is readable by any party and
// cannot answer 406. Without a party, the user must assume one first.
function safeLandingPage(): string | undefined {
  const stored = getStorage().getItem(sessionInfoKey);
  if (!stored) return undefined;
  try {
    return JSON.parse(stored).party_id === undefined
      ? "#/login/assumeParty"
      : "#/";
  } catch {
    return "#/";
  }
}

let storageListenerRegistered = false;

export function authProvider(queryClient: QueryClient): AuthProvider {
  // when another tab assumes/unassumes a party (or logs out), refresh this tab
  if (!storageListenerRegistered) {
    storageListenerRegistered = true;
    window.addEventListener("storage", (event) => {
      if (event.key !== null && event.key !== sessionInfoKey) return;

      // session removed in another tab (logout or storage cleared)
      if (!getStorage().getItem(sessionInfoKey)) {
        queryClient.clear();
        window.location.hash = "#/login";
        window.location.reload();
        return;
      }

      queryClient.invalidateQueries({ queryKey: ["auth"] });

      // follow the other tab: unassumed -> assume page, assumed -> dashboard
      try {
        const before = event.oldValue ? JSON.parse(event.oldValue) : null;
        const after = event.newValue ? JSON.parse(event.newValue) : null;
        if (!before || !after) return;
        if (before.party_id === after.party_id) return;
        window.location.hash =
          after.party_id === undefined ? "#/login/assumeParty" : "#/";
      } catch {
        // ignore malformed values
      }
    });
  }

  const getIdentity = async () => {
    const sessionInfoString = getStorage().getItem(sessionInfoKey);
    if (!sessionInfoString) return Promise.reject();

    const sessionInfo = JSON.parse(sessionInfoString);

    const role = sessionInfo["role"];
    const entity_name = sessionInfo["entity_name"];
    const party_name = sessionInfo["party_name"];

    const avatar = await toDataURL(roleAvatars[role]);

    return Promise.resolve<FlexIdentity>({
      id: sessionInfo["sub"],
      entityID: sessionInfo["entity_id"],
      entityName: entity_name,
      partyID: sessionInfo["party_id"],
      partyName: party_name,
      fullName: party_name ? `${entity_name} as ${party_name}` : entity_name,
      role: role,
      avatar: avatar as string,
    });
  };

  // we are abusing the login function to assume a party
  // if party_id is null, we are resetting the assumed party
  const assumeParty = async (party_id: number | null) => {
    const sessionInfoString = getStorage().getItem(sessionInfoKey);
    if (!sessionInfoString) return Promise.reject();
    const sessionInfo = JSON.parse(sessionInfoString);

    if (party_id === null && sessionInfo["party_id"] === undefined) {
      // we are entity, so nothing to unassume
      return Promise.resolve({ redirectTo: false });
    }

    if (party_id !== null && sessionInfo["party_id"] !== undefined) {
      // the backend only assumes from an entity session, so go back to
      // entity first. This also covers a stale localStorage (e.g. another
      // tab assumed a party), where the DELETE can fail because the cookie
      // is already a bare entity. Then the POST below decides.
      try {
        await fetchJsonWithRefresh(`${authURL}/assume`, {
          method: "DELETE",
        });
      } catch {
        // ignore
      }
    }

    if (party_id !== null) {
      // assume party
      const { status, body } = await fetchJsonWithRefresh(`${authURL}/assume`, {
        method: "POST",
        headers: new Headers({
          "Content-Type": "application/x-www-form-urlencoded",
        }),
        body: "party_id=" + party_id,
      });

      if (status !== 200) {
        return Promise.reject();
      }

      getStorage().setItem(sessionInfoKey, body);
    } else {
      // unassume party
      const { status, body } = await fetchJsonWithRefresh(`${authURL}/assume`, {
        method: "DELETE",
      });

      if (status !== 200) {
        return Promise.reject();
      }

      getStorage().setItem(sessionInfoKey, body);
    }

    return Promise.resolve({ redirectTo: false });
  };

  // the server answers 400 invalid_grant when the session has ended, or does
  // not belong to the user of the access token
  const isSessionEnded = (error: unknown) =>
    error instanceof HttpError &&
    error.status === 400 &&
    error.body?.error === "invalid_grant";

  return {
    login: async ({ party_id }) => {
      try {
        return await assumeParty(party_id);
      } catch (error) {
        if (isSessionEnded(error)) {
          // the server has ended the session: the user must log in again
          getStorage().removeItem(sessionInfoKey);
          window.location.hash = "#/login";
          return Promise.reject();
        }
        throw error;
      }
    },
    logout: async () => {
      getStorage().clear();
      return Promise.resolve();
    },
    getIdentity: getIdentity,
    checkAuth: async () => {
      const sessionInfoString = getStorage().getItem(sessionInfoKey);
      let sessionInfo = null;
      if (!sessionInfoString) {
        const { status, body, json } = await fetchJsonWithRefresh(
          `${authURL}/session`,
        );

        if (status == 200) {
          sessionInfo = json;
          getStorage().setItem(sessionInfoKey, body);
          // make sure permissions are refetched with the correct role
          queryClient.invalidateQueries({
            queryKey: ["auth", "getPermissions"],
          });
        }
      } else {
        sessionInfo = JSON.parse(sessionInfoString);
      }

      if (!sessionInfo) {
        // still no session means that we are not logged in and must reject
        // returning reject will call logout and redirect to the login page
        return Promise.reject();
      }

      return Promise.resolve();
    },
    checkError: async (error) => {
      // A single-object read answered 406: the page cannot render its record.
      // Writes are left to the form, which shows the message of the error (so
      // the user does not lose what they have entered, and maybe they can
      // re-assume the right party on another tab).
      if (isNotAcceptableError(error) && isReadMethod(error.method)) {
        const target = getStorage().getItem(sessionInfoKey)
          ? safeLandingPage()
          : undefined;
        // already on the landing page: redirecting would loop
        if (target === undefined || window.location.hash === target) {
          return Promise.resolve();
        }
        return Promise.reject({
          redirectTo: target,
          logoutUser: false,
          message: error.message,
        });
      }

      const status = error.status;
      if (status === 401 || status === 403) {
        // the access token is refreshed when it has expired, so a 401 here
        // means that the session is over. The session information was removed
        // when the server ended the session, and then we must log in again.
        // Without that information, it can be a 403 for another reason.
        if (!getStorage().getItem(sessionInfoKey)) {
          return Promise.reject();
        }
      }
      return Promise.resolve();
    },
    getPermissions: () => {
      const sessionInfoString = getStorage().getItem(sessionInfoKey);

      // no session, no permissions
      if (!sessionInfoString)
        return Promise.resolve(permissions("flex_anonymous"));

      const sessionInfo = JSON.parse(sessionInfoString);
      const role = sessionInfo["role"];
      return Promise.resolve(
        role ? permissions(role) : permissions("flex_entity"),
      );
    },
  };
}
