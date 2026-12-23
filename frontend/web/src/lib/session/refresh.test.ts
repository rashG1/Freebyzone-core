import { afterEach, expect, test, vi } from "vitest";
import { refreshSession } from "@/lib/session/refresh";

const tokens = { accessToken: "new-access", refreshToken: "new-refresh", expiresInSeconds: 600 };

afterEach(() => vi.unstubAllGlobals());

function stubGateway(status: number, body: unknown = {}) {
  const fetch = vi.fn(async () => Response.json(body, { status }));
  vi.stubGlobal("fetch", fetch);
  return fetch;
}

test("many requests with one refresh token call the gateway once", async () => {
  const fetch = stubGateway(200, tokens);
  const results = await Promise.all(Array.from({ length: 20 }, () => refreshSession("shared")));
  const late = await refreshSession("shared");

  expect(fetch).toHaveBeenCalledTimes(1);
  expect([...results, late].every((result) => result.status === "active")).toBe(true);
});

test("a rejected token ends the session", async () => {
  stubGateway(401);
  expect(await refreshSession("rejected")).toEqual({ status: "ended" });
});

test("a server problem does not end the session and can be tried again", async () => {
  stubGateway(503);
  expect(await refreshSession("retry")).toEqual({ status: "unavailable" });
  stubGateway(200, tokens);
  expect(await refreshSession("retry")).toEqual({ status: "active", tokens });
});

test("an unreachable gateway does not end the session", async () => {
  vi.stubGlobal("fetch", vi.fn(async () => Promise.reject(new TypeError("network"))));
  expect(await refreshSession("offline")).toEqual({ status: "unavailable" });
});
