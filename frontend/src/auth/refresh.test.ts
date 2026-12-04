import { getStorage, HttpError } from "react-admin";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import {
  fetchJsonWithRefresh,
  isNotAcceptableError,
  isReadMethod,
  fetchWithRefresh,
  refreshSession,
} from "./refresh";
import { sessionInfoKey } from "./sessionInfo";

const session = {
  entity_id: 1,
  entity_name: "Person",
  exp: 1000,
  role: "flex_entity",
};

const json = (body: unknown, status = 200, headers: HeadersInit = {}) =>
  new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json", ...headers },
  });

const empty = (status: number, headers: HeadersInit = {}) =>
  new Response(null, { status, headers });

// the URLs that were called, in order
const calls = (fetchMock: ReturnType<typeof vi.fn>) =>
  fetchMock.mock.calls.map(([input]) =>
    input instanceof Request ? input.url : String(input),
  );

const isRefresh = (url: string) => url.endsWith("/auth/v1/refresh");

describe("session refresh", () => {
  let fetchMock: ReturnType<typeof vi.fn>;

  beforeEach(() => {
    fetchMock = vi.fn();
    vi.stubGlobal("fetch", fetchMock);
    getStorage().removeItem(sessionInfoKey);
  });

  afterEach(() => {
    vi.useRealTimers();
    vi.unstubAllGlobals();
  });

  describe("refreshSession", () => {
    it("posts to the refresh endpoint, and reports a refreshed session", async () => {
      fetchMock.mockResolvedValueOnce(json(session));

      expect(await refreshSession()).toBe("refreshed");

      const [url, init] = fetchMock.mock.calls[0];
      expect(isRefresh(url)).toBe(true);
      expect(init.method).toBe("POST");
    });

    it("runs one refresh at a time, whatever the number of callers", async () => {
      let answer!: (response: Response) => void;
      fetchMock.mockReturnValueOnce(
        new Promise<Response>((resolve) => (answer = resolve)),
      );

      const results = [refreshSession(), refreshSession(), refreshSession()];
      answer(json(session));

      expect(await Promise.all(results)).toEqual([
        "refreshed",
        "refreshed",
        "refreshed",
      ]);
      expect(fetchMock).toHaveBeenCalledTimes(1);
    });

    it("can refresh again once a refresh is done", async () => {
      fetchMock.mockImplementation(async () => json(session));

      await refreshSession();
      await refreshSession();

      expect(fetchMock).toHaveBeenCalledTimes(2);
    });

    it("forgets the session information when the server has ended the session", async () => {
      getStorage().setItem(sessionInfoKey, JSON.stringify(session));
      fetchMock.mockResolvedValueOnce(json({ error: "invalid_grant" }, 400));

      expect(await refreshSession()).toBe("ended");
      expect(getStorage().getItem(sessionInfoKey)).toBeNull();
    });

    it("keeps the session information when the server cannot be reached or fails", async () => {
      getStorage().setItem(sessionInfoKey, JSON.stringify(session));

      fetchMock.mockRejectedValueOnce(new TypeError("network"));
      expect(await refreshSession()).toBe("unavailable");

      fetchMock.mockResolvedValueOnce(empty(500));
      expect(await refreshSession()).toBe("unavailable");

      expect(getStorage().getItem(sessionInfoKey)).not.toBeNull();
    });

    it("waits for the time that the server says, when another request is refreshing", async () => {
      vi.useFakeTimers();
      fetchMock.mockResolvedValueOnce(empty(409, { "Retry-After": "2" }));

      let done = false;
      const result = refreshSession().then((r) => {
        done = true;
        return r;
      });

      await vi.advanceTimersByTimeAsync(1900);
      expect(done).toBe(false);
      await vi.advanceTimersByTimeAsync(200);
      expect(await result).toBe("refreshed");
    });

    it("stores the session information only when it changed, as other tabs react to changes", async () => {
      const stored = () => JSON.parse(getStorage().getItem(sessionInfoKey)!);
      fetchMock.mockImplementation(async () => json({ ...session, exp: 2000 }));

      // nothing stored: the user is logged in, so it is stored
      await refreshSession();
      expect(stored().exp).toBe(2000);

      // the same information with another expiration time: left alone
      fetchMock.mockImplementation(async () => json({ ...session, exp: 2500 }));
      await refreshSession();
      expect(stored().exp).toBe(2000);

      // another identity: stored
      fetchMock.mockImplementation(async () =>
        json({
          ...session,
          exp: 3000,
          party_id: 7,
          role: "flex_system_operator",
        }),
      );
      await refreshSession();
      expect(stored()).toMatchObject({ exp: 3000, party_id: 7 });
    });
  });

  describe("fetchWithRefresh", () => {
    it("does not refresh when the answer is not 401", async () => {
      fetchMock.mockResolvedValueOnce(json({ ok: true }));

      const response = await fetchWithRefresh("https://flex.test/api/v1/party");

      expect(response.status).toBe(200);
      expect(fetchMock).toHaveBeenCalledTimes(1);
    });

    it("does not refresh on 403", async () => {
      fetchMock.mockResolvedValueOnce(empty(403));

      const response = await fetchWithRefresh("https://flex.test/api/v1/party");

      expect(response.status).toBe(403);
      expect(fetchMock).toHaveBeenCalledTimes(1);
    });

    it("refreshes on 401 and sends the request again", async () => {
      fetchMock
        .mockResolvedValueOnce(empty(401))
        .mockResolvedValueOnce(json(session))
        .mockResolvedValueOnce(json({ ok: true }));

      const response = await fetchWithRefresh("https://flex.test/api/v1/party");

      expect(response.status).toBe(200);
      expect(calls(fetchMock).map(isRefresh)).toEqual([false, true, false]);
    });

    it("sends a request with a body again with the same body (the generated client sends Requests)", async () => {
      fetchMock
        .mockResolvedValueOnce(empty(401))
        .mockResolvedValueOnce(json(session))
        .mockResolvedValueOnce(json({ ok: true }));
      const request = new Request("https://flex.test/api/v1/party", {
        method: "POST",
        body: JSON.stringify({ name: "A party" }),
      });

      await fetchWithRefresh(request);

      const retried = fetchMock.mock.calls[2][0] as Request;
      expect(retried.method).toBe("POST");
      expect(await retried.text()).toBe('{"name":"A party"}');
    });

    it("gives the 401 back when the session has ended, without sending the request again", async () => {
      fetchMock
        .mockResolvedValueOnce(empty(401))
        .mockResolvedValueOnce(json({ error: "invalid_grant" }, 400));

      const response = await fetchWithRefresh("https://flex.test/api/v1/party");

      expect(response.status).toBe(401);
      expect(fetchMock).toHaveBeenCalledTimes(2);
    });

    it("gives the 401 back when the refresh cannot be done", async () => {
      fetchMock
        .mockResolvedValueOnce(empty(401))
        .mockRejectedValueOnce(new TypeError("network"));

      const response = await fetchWithRefresh("https://flex.test/api/v1/party");

      expect(response.status).toBe(401);
    });

    it("gives up after a few refreshes, not to loop on a 401 that a refresh does not fix", async () => {
      fetchMock.mockImplementation(async (input: RequestInfo | URL) =>
        isRefresh(String(input)) ? json(session) : empty(401),
      );

      const response = await fetchWithRefresh("https://flex.test/api/v1/party");

      expect(response.status).toBe(401);
      expect(calls(fetchMock).filter(isRefresh)).toHaveLength(2);
    });

    it("runs one refresh for requests that fail together", async () => {
      let refreshes = 0;
      let expired = true;
      fetchMock.mockImplementation(async (input: RequestInfo | URL) => {
        if (isRefresh(String(input))) {
          refreshes++;
          expired = false;
          return json(session);
        }
        return expired ? empty(401) : json({ ok: true });
      });

      const responses = await Promise.all(
        ["a", "b", "c", "d"].map((p) =>
          fetchWithRefresh(`https://flex.test/api/v1/${p}`),
        ),
      );

      expect(responses.map((r) => r.status)).toEqual([200, 200, 200, 200]);
      expect(refreshes).toBe(1);
    });
  });

  describe("fetchJsonWithRefresh", () => {
    it("returns the answer", async () => {
      fetchMock.mockResolvedValueOnce(json({ id: 1 }));

      const { status, json: body } = await fetchJsonWithRefresh(
        "https://flex.test/api/v1/party",
      );

      expect(status).toBe(200);
      expect(body).toEqual({ id: 1 });
    });

    it("refreshes on 401 and sends the request again", async () => {
      fetchMock
        .mockResolvedValueOnce(json({ message: "no" }, 401))
        .mockResolvedValueOnce(json(session))
        .mockResolvedValueOnce(json({ id: 1 }));

      const { json: body } = await fetchJsonWithRefresh(
        "https://flex.test/api/v1/party",
      );

      expect(body).toEqual({ id: 1 });
      expect(calls(fetchMock).map(isRefresh)).toEqual([false, true, false]);
    });

    it("throws the error of the request when the session has ended", async () => {
      fetchMock
        .mockResolvedValueOnce(json({ message: "no" }, 401))
        .mockResolvedValueOnce(json({ error: "invalid_grant" }, 400));

      const failure = await fetchJsonWithRefresh(
        "https://flex.test/api/v1/party",
      ).catch((e) => e);

      expect(failure).toBeInstanceOf(HttpError);
      expect(failure.status).toBe(401);
    });

    it("does not refresh for other errors", async () => {
      fetchMock.mockResolvedValueOnce(json({ message: "forbidden" }, 403));

      const failure = await fetchJsonWithRefresh(
        "https://flex.test/api/v1/party",
      ).catch((e) => e);

      expect(failure.status).toBe(403);
      expect(fetchMock).toHaveBeenCalledTimes(1);
    });

    it("tags a 406 with the method, and words it for the user", async () => {
      fetchMock.mockImplementation(async () =>
        json({ code: "PGRST116", message: "x" }, 406),
      );

      const read = await fetchJsonWithRefresh("http://x/api/v1/a/1").catch(
        (e) => e,
      );
      const write = await fetchJsonWithRefresh("http://x/api/v1/a/1", {
        method: "patch",
      }).catch((e) => e);

      expect(isNotAcceptableError(read) && isReadMethod(read.method)).toBe(
        true,
      );
      expect(isNotAcceptableError(write) && isReadMethod(write.method)).toBe(
        false,
      );
      expect(write.message).toMatch(/could not be saved/);
      expect(calls(fetchMock).some(isRefresh)).toBe(false);
    });
  });
});
