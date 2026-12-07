import type { AuthProvider } from "react-admin";

const isAuthError = (error: unknown) => {
  const status = (error as { status?: number } | null)?.status;
  return status === 401 || status === 403;
};

/**
 * Retry predicate for queries: auth errors are never retried (the session was
 * already refreshed by the API client, and a retry cannot succeed), other
 * errors use the React Query default of three retries.
 */
export const retryUnlessAuthError = (failureCount: number, error: unknown) =>
  !isAuthError(error) && failureCount < 3;

let loggingOut = false;

/**
 * Global error handler for queries and mutations that bypass the React-Admin
 * data provider. On 401/403 the auth provider decides whether the session is
 * over (it rejects), in which case we log out and go to the login page. A 403
 * on a valid session does not log the user out.
 */
export async function handleAuthError(
  error: unknown,
  auth: Pick<AuthProvider, "checkError" | "logout">,
  onLogout?: () => void,
): Promise<void> {
  if (!isAuthError(error)) return;
  if (loggingOut) return;

  try {
    await auth.checkError(error);
  } catch {
    loggingOut = true;
    try {
      await auth.logout({});
      onLogout?.();
      window.location.hash = "#/login";
    } finally {
      loggingOut = false;
    }
  }
}
