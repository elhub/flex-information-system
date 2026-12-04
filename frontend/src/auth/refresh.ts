import { fetchUtils, getStorage, HttpError } from "react-admin";
import { serverURL } from "../serverURL";
import { sessionInfoKey } from "./sessionInfo";

// The access token of the user is short-lived (2 minutes). When it expires, the
// API answers 401. As long as the session lives, the refresh endpoint then gives
// new cookies, with an access token that has exactly the same claims, and the
// request that failed can be sent again. The cookies are not readable by
// scripts, and shared by all tabs.

const refreshURL = `${serverURL}/auth/v1/refresh`;

// how many times a request is sent again after a refresh. More than once, as
// a refresh by another tab may not have set its cookies yet.
const MAX_REFRESHES = 2;

const DEFAULT_RETRY_AFTER_MS = 1000;

export type RefreshResult =
  // the cookies are new, or being renewed by another request: send the request again
  | "refreshed"
  // the session is over: the user must log in again
  | "ended"
  // the server could not be asked, or failed: nothing is known about the session
  | "unavailable";

let inFlight: Promise<RefreshResult> | undefined;

/**
 * Refreshes the session. Only one refresh runs at a time in a tab: calls made
 * while one is in flight wait for it. Each token can only be used once, so
 * parallel refreshes would end the session.
 */
export function refreshSession(): Promise<RefreshResult> {
  inFlight ??= doRefresh().finally(() => {
    inFlight = undefined;
  });
  return inFlight;
}

async function doRefresh(): Promise<RefreshResult> {
  let response: Response;
  try {
    response = await fetch(refreshURL, {
      method: "POST",
      headers: { Accept: "application/json" },
    });
  } catch {
    return "unavailable";
  }

  if (response.status === 200) {
    storeSessionInfo(await response.text());
    return "refreshed";
  }

  if (response.status === 409) {
    // another request has just refreshed the session, and its response will
    // set the new cookies: wait a little, and let the caller send its request
    const retryAfter = Number(response.headers.get("Retry-After"));
    await sleep(retryAfter > 0 ? retryAfter * 1000 : DEFAULT_RETRY_AFTER_MS);
    return "refreshed";
  }

  if (response.status === 400) {
    // the server has ended the session, and unset the cookies. Forgetting the
    // session information makes all tabs go to the login page.
    getStorage().removeItem(sessionInfoKey);
    return "ended";
  }

  return "unavailable";
}

const sleep = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms));

// A refresh gives the same session information, except for the expiration time
// of the access token, which nothing depends on. The storage is shared by all
// tabs, which react to changes, so it is only written when something changed.
function storeSessionInfo(body: string) {
  const storage = getStorage();
  const stored = storage.getItem(sessionInfoKey);
  if (stored && sameIdentity(stored, body)) return;
  storage.setItem(sessionInfoKey, body);
}

function sameIdentity(a: string, b: string): boolean {
  try {
    return withoutExp(a) === withoutExp(b);
  } catch {
    return false;
  }
}

function withoutExp(sessionInfo: string): string {
  const info = JSON.parse(sessionInfo);
  delete info.exp;
  return JSON.stringify(Object.entries(info).sort());
}

/**
 * Like `fetch`, but when the answer is 401 the session is refreshed and the
 * request is sent again. The answer of the last attempt is returned. Works for
 * the generated API client too, which calls fetch with a `Request`.
 */
export async function fetchWithRefresh(
  input: RequestInfo | URL,
  init?: RequestInit,
): Promise<Response> {
  // a request with a body can only be sent once, so keep a copy for the retries
  const template = input instanceof Request ? input.clone() : input;
  let response = await fetch(input, init);

  for (
    let refreshes = 0;
    response.status === 401 && refreshes < MAX_REFRESHES;
    refreshes++
  ) {
    if ((await refreshSession()) !== "refreshed") break;
    response = await fetch(
      template instanceof Request ? template.clone() : template,
      init,
    );
  }
  return response;
}

/**
 * Like `fetchUtils.fetchJson` of React-Admin, but when the answer is 401 the
 * session is refreshed and the request is sent again.
 */
export async function fetchJsonWithRefresh(
  url: string,
  options?: fetchUtils.Options,
) {
  for (let refreshes = 0; ; refreshes++) {
    try {
      return await fetchUtils.fetchJson(url, options);
    } catch (error) {
      if (error instanceof HttpError && error.status === 406) {
        throw describeNotAcceptable(error, options?.method);
      }
      const unauthorized = error instanceof HttpError && error.status === 401;
      if (!unauthorized || refreshes >= MAX_REFRESHES) throw error;
      if ((await refreshSession()) !== "refreshed") throw error;
    }
  }
}

export type NotAcceptableError = HttpError & { method: string };

export const isNotAcceptableError = (
  error: unknown,
): error is NotAcceptableError =>
  error instanceof HttpError &&
  error.status === 406 &&
  typeof (error as Partial<NotAcceptableError>).method === "string";

export const isReadMethod = (method: string) =>
  method === "GET" || method === "HEAD";

// The API answers 406 when a single object is requested and the row is not
// visible to the current identity: it was removed, or the session now belongs
// to another party (e.g. after assuming a party in another tab). The request
// method is kept so that the auth provider can tell reads from writes.
function describeNotAcceptable(
  error: HttpError,
  method: string = "GET",
): NotAcceptableError {
  const upper = method.toUpperCase();
  error.message = isReadMethod(upper)
    ? "This resource no longer exists, or is not available to your current party."
    : "This change could not be saved: the resource no longer exists, or is not available to your current party. Your session may have changed in another tab.";
  return Object.assign(error, { method: upper });
}
