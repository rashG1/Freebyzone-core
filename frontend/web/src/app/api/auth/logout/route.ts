import { cookies } from "next/headers";
import { done, fail } from "@/lib/auth-api";
import { callGateway } from "@/lib/gateway";
import { isSameOrigin } from "@/lib/request-guard";
import { REFRESH_COOKIE, clearSession } from "@/lib/session/cookies";

export async function POST(request: Request) {
  if (!isSameOrigin(request)) return fail(403, "This request was not allowed.");

  const refreshToken = (await cookies()).get(REFRESH_COOKIE)?.value;
  if (refreshToken) await callGateway("/api/auth/logout", { method: "POST", json: { refreshToken } });

  const response = done();
  clearSession(response.cookies);
  return response;
}
