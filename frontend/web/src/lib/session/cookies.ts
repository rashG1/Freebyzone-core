import type { Tokens } from "@/lib/session/tokens";

const secure = process.env.NODE_ENV === "production";
const prefix = secure ? "__Host-" : "";

export const ACCESS_COOKIE = `${prefix}fz_access`;
export const REFRESH_COOKIE = `${prefix}fz_refresh`;

const THIRTY_DAYS = 30 * 24 * 60 * 60;
const EXPIRY_MARGIN = 30;

const base = { httpOnly: true, secure, sameSite: "lax", path: "/" } as const;

type SessionCookie = typeof base & { name: string; value: string; maxAge?: number; expires?: Date };
type CookieWriter = { set(cookie: SessionCookie): unknown };

export function writeSession(cookies: CookieWriter, tokens: Tokens) {
  const accessAge = Math.max(1, Math.floor(tokens.expiresInSeconds - EXPIRY_MARGIN));
  cookies.set({ ...base, name: ACCESS_COOKIE, value: tokens.accessToken, maxAge: accessAge });
  cookies.set({ ...base, name: REFRESH_COOKIE, value: tokens.refreshToken, maxAge: THIRTY_DAYS });
}

export function clearSession(cookies: CookieWriter) {
  cookies.set({ ...base, name: ACCESS_COOKIE, value: "", expires: new Date(0) });
  cookies.set({ ...base, name: REFRESH_COOKIE, value: "", expires: new Date(0) });
}
