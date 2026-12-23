import { NextResponse, type NextRequest } from "next/server";
import { contentSecurityPolicy } from "@/lib/csp";
import { ACCESS_COOKIE, REFRESH_COOKIE, clearSession, writeSession } from "@/lib/session/cookies";
import { refreshSession, type RefreshResult } from "@/lib/session/refresh";
import { SESSION_HEADER, type SessionStatus } from "@/lib/session/status";

export async function proxy(request: NextRequest) {
  const nonce = Buffer.from(crypto.randomUUID()).toString("base64");
  const policy = contentSecurityPolicy(nonce, process.env.NODE_ENV === "development");

  const refreshToken = request.cookies.get(REFRESH_COOKIE)?.value;
  let status: SessionStatus = request.cookies.get(ACCESS_COOKIE)?.value ? "active" : "guest";
  let refreshed: RefreshResult | null = null;

  if (status === "guest" && refreshToken) {
    refreshed = await refreshSession(refreshToken);
    status = refreshed.status;
    if (refreshed.status === "active") {
      request.cookies.set(ACCESS_COOKIE, refreshed.tokens.accessToken);
      request.cookies.set(REFRESH_COOKIE, refreshed.tokens.refreshToken);
    }
  }

  const headers = new Headers(request.headers);
  headers.set("Content-Security-Policy", policy);
  headers.set(SESSION_HEADER, status);

  const response = NextResponse.next({ request: { headers } });
  response.headers.set("Content-Security-Policy", policy);
  if (refreshed?.status === "active") writeSession(response.cookies, refreshed.tokens);
  if (refreshed?.status === "ended") clearSession(response.cookies);
  return response;
}

export const config = {
  matcher: ["/((?!api/auth/(?:login|register|logout)|api/images/|_next/static|_next/image|favicon.ico|icon.svg).*)"],
};
