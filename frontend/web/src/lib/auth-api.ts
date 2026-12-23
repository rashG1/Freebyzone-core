import "server-only";
import { NextResponse } from "next/server";
import { z } from "zod";
import { callGateway } from "@/lib/gateway";
import { isSameOrigin } from "@/lib/request-guard";
import { homeFor } from "@/lib/roles";
import { writeSession } from "@/lib/session/cookies";
import { readTokens } from "@/lib/session/tokens";
import { fetchUser } from "@/lib/session/user";

export type AuthError = { message: string; fields?: Record<string, string> };

const noStore = { "Cache-Control": "no-store" };
const UNAVAILABLE = "FreebyZone is not available right now. Please try again soon.";
const problem = z.object({ detail: z.string().max(300) });

export function fail(status: number, message: string, fields?: Record<string, string>) {
  return NextResponse.json<AuthError>({ message, fields }, { status, headers: noStore });
}

export function done(extra: { testMessage?: string; home?: string } = {}) {
  return NextResponse.json({ ok: true, ...extra }, { headers: noStore });
}

export async function readInput<T>(request: Request, schema: z.ZodType<T>) {
  if (!isSameOrigin(request)) return { error: fail(403, "This request was not allowed.") };
  if (!request.headers.get("content-type")?.startsWith("application/json")) {
    return { error: fail(415, "This request was not allowed.") };
  }
  const parsed = schema.safeParse(await request.json().catch(() => null));
  if (parsed.success) return { data: parsed.data };

  const fields: Record<string, string> = {};
  for (const issue of parsed.error.issues) fields[String(issue.path[0] ?? "form")] ??= issue.message;
  return { error: fail(400, "Please check the details you entered.", fields) };
}

export async function gatewayError(response: Response | null) {
  if (!response || response.status >= 500) return fail(503, UNAVAILABLE);
  const parsed = problem.safeParse(await response.json().catch(() => null));
  return fail(response.status, parsed.success ? parsed.data.detail : "Something went wrong. Please try again.");
}

export async function startSession(path: string, json: unknown) {
  const response = await callGateway(path, { method: "POST", json });
  if (!response?.ok) return gatewayError(response);
  const tokens = await readTokens(response);
  if (!tokens) return fail(503, UNAVAILABLE);

  const found = await fetchUser(tokens.accessToken);
  const result = done({ home: found.status === "found" ? homeFor(found.user.roles) : "/" });
  writeSession(result.cookies, tokens);
  return result;
}
