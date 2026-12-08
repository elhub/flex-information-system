import { beforeEach, describe, expect, it, vi } from "vitest";
import { handleAuthError, retryUnlessAuthError } from "./handleAuthError";
import { ApiError, throwOnError } from "../util";

const makeAuth = (rejects: boolean) => ({
  checkError: vi.fn(() => (rejects ? Promise.reject() : Promise.resolve())),
  logout: vi.fn(() => Promise.resolve()),
});

describe("handleAuthError", () => {
  beforeEach(() => {
    window.location.hash = "";
  });

  it("logs out and redirects when checkError rejects on 401", async () => {
    const auth = makeAuth(true);
    const onLogout = vi.fn();
    await handleAuthError({ status: 401 }, auth, onLogout);
    expect(auth.logout).toHaveBeenCalledTimes(1);
    expect(onLogout).toHaveBeenCalled();
    expect(window.location.hash).toBe("#/login");
  });

  it("does not log out on 403 when the session is valid", async () => {
    const auth = makeAuth(false);
    await handleAuthError({ status: 403 }, auth);
    expect(auth.checkError).toHaveBeenCalled();
    expect(auth.logout).not.toHaveBeenCalled();
    expect(window.location.hash).toBe("");
  });

  it("logs out once for concurrent auth errors", async () => {
    const auth = makeAuth(true);
    const onLogout = vi.fn();
    await Promise.all([
      handleAuthError({ status: 401 }, auth, onLogout),
      handleAuthError({ status: 401 }, auth, onLogout),
      handleAuthError({ status: 401 }, auth, onLogout),
    ]);
    expect(auth.logout).toHaveBeenCalledTimes(1);
    expect(onLogout).toHaveBeenCalledTimes(1);
  });

  it("ignores other errors", async () => {
    const auth = makeAuth(true);
    await handleAuthError({ status: 500 }, auth);
    await handleAuthError(new Error("x"), auth);
    expect(auth.checkError).not.toHaveBeenCalled();
  });
});

describe("throwOnError", () => {
  it("keeps the HTTP status and body fields", () => {
    try {
      throwOnError({
        data: undefined,
        error: { code: "X", message: "nope" },
        response: { headers: new Headers(), status: 401 },
      });
      expect.unreachable();
    } catch (e: any) {
      expect(e).toBeInstanceOf(ApiError);
      expect(e.status).toBe(401);
      expect(e.code).toBe("X");
      expect(e.message).toBe("nope");
    }
  });
});

describe("retryUnlessAuthError", () => {
  it("does not retry 401/403", () => {
    expect(retryUnlessAuthError(0, { status: 401 })).toBe(false);
    expect(retryUnlessAuthError(0, { status: 403 })).toBe(false);
  });

  it("retries other errors up to three times", () => {
    expect(retryUnlessAuthError(0, { status: 500 })).toBe(true);
    expect(retryUnlessAuthError(2, new Error("x"))).toBe(true);
    expect(retryUnlessAuthError(3, { status: 500 })).toBe(false);
  });
});
