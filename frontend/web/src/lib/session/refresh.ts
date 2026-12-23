import "server-only";
import { callGateway } from "@/lib/gateway";
import { readTokens, type Tokens } from "@/lib/session/tokens";

export type RefreshResult =
  | { status: "active"; tokens: Tokens }
  | { status: "ended" }
  | { status: "unavailable" };

const KEEP_RESULT_MS = 30_000;
const running = new Map<string, Promise<RefreshResult>>();

export function refreshSession(refreshToken: string): Promise<RefreshResult> {
  const existing = running.get(refreshToken);
  if (existing) return existing;

  const request = requestNewTokens(refreshToken);
  running.set(refreshToken, request);
  void request.then((result) => {
    if (result.status === "unavailable") running.delete(refreshToken);
    else setTimeout(() => running.delete(refreshToken), KEEP_RESULT_MS).unref();
  });
  return request;
}

async function requestNewTokens(refreshToken: string): Promise<RefreshResult> {
  const response = await callGateway("/api/auth/refresh", { method: "POST", json: { refreshToken } });
  if (!response) return { status: "unavailable" };
  if ([400, 401, 403].includes(response.status)) return { status: "ended" };
  if (!response.ok) return { status: "unavailable" };

  const tokens = await readTokens(response);
  return tokens ? { status: "active", tokens } : { status: "unavailable" };
}
