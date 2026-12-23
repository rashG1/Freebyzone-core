import "server-only";
import { headers } from "next/headers";
import { redirect } from "next/navigation";
import { SESSION_HEADER, type SessionStatus } from "@/lib/session/status";

export async function getSessionStatus(): Promise<SessionStatus> {
  const value = (await headers()).get(SESSION_HEADER);
  return value === "active" || value === "ended" || value === "unavailable" ? value : "guest";
}

export async function requireSession(currentPath: string) {
  const status = await getSessionStatus();
  if (status === "active") return;
  if (status === "unavailable") throw new Error("The login service is not available");

  const query = new URLSearchParams({ next: currentPath });
  if (status === "ended") query.set("reason", "ended");
  redirect(`/login?${query}`);
}
