import "server-only";
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { cache } from "react";
import { z } from "zod";
import { callGateway } from "@/lib/gateway";
import { hasRole, roles, type Role } from "@/lib/roles";
import { ACCESS_COOKIE } from "@/lib/session/cookies";
import { requireSession } from "@/lib/session/server";

const userSchema = z.object({
  id: z.string(),
  name: z.string(),
  phone: z.string(),
  roles: z.array(z.enum(roles)),
});

export type User = z.infer<typeof userSchema>;
type UserResult = { status: "found"; user: User } | { status: "refused" } | { status: "unavailable" };

export async function fetchUser(accessToken: string): Promise<UserResult> {
  const response = await callGateway("/api/auth/me", { accessToken });
  if (!response || response.status >= 500) return { status: "unavailable" };
  if (!response.ok) return { status: "refused" };
  const parsed = userSchema.safeParse(await response.json().catch(() => null));
  return parsed.success ? { status: "found", user: parsed.data } : { status: "unavailable" };
}

const loadUser = cache(async (): Promise<UserResult> => {
  const accessToken = (await cookies()).get(ACCESS_COOKIE)?.value;
  return accessToken ? fetchUser(accessToken) : { status: "refused" };
});

export async function getUser() {
  const result = await loadUser();
  return result.status === "found" ? result.user : null;
}

export async function requireRole(currentPath: string, allowed: readonly Role[]) {
  await requireSession(currentPath);
  const result = await loadUser();
  if (result.status === "unavailable") throw new Error("The login service is not available");
  if (result.status === "refused" || !hasRole(result.user.roles, allowed)) redirect("/no-access");
  return result.user;
}
