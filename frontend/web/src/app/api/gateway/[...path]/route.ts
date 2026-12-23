import { cookies } from "next/headers";
import { fail } from "@/lib/auth-api";
import { callGateway } from "@/lib/gateway";
import { isSameOrigin } from "@/lib/request-guard";
import { ACCESS_COOKIE } from "@/lib/session/cookies";
import { getSessionStatus } from "@/lib/session/server";

const ALLOWED = new Set(["businesses", "rooms", "offers", "claims", "redemptions"]);
const MAX_BODY = 1_000_000;

async function forward(request: Request, { params }: { params: Promise<{ path: string[] }> }) {
  if (request.method !== "GET" && !isSameOrigin(request)) return fail(403, "This request was not allowed.");

  const { path } = await params;
  if (!ALLOWED.has(path[0] ?? "") || path.some((part) => !/^[\w-]+$/.test(part))) return fail(404, "Not found.");
  if ((await getSessionStatus()) === "unavailable") {
    return fail(503, "FreebyZone is not available right now. Please try again soon.");
  }

  const body = request.method === "GET" ? undefined : await request.arrayBuffer();
  if (body && body.byteLength > MAX_BODY) return fail(413, "This is too large to send.");

  const response = await callGateway(`/api/${path.join("/")}${new URL(request.url).search}`, {
    method: request.method,
    body,
    contentType: request.headers.get("content-type"),
    accessToken: (await cookies()).get(ACCESS_COOKIE)?.value,
  });
  if (!response) return fail(503, "FreebyZone is not available right now. Please try again soon.");

  const headers = new Headers({ "Cache-Control": "no-store" });
  for (const name of ["content-type", "x-correlation-id"]) {
    const value = response.headers.get(name);
    if (value) headers.set(name, value);
  }
  return new Response(response.body, { status: response.status, headers });
}

export { forward as DELETE, forward as GET, forward as PATCH, forward as POST, forward as PUT };
