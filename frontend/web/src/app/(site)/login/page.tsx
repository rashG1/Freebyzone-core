import type { Metadata } from "next";
import { redirect } from "next/navigation";
import { AuthPage } from "@/components/auth-page";
import { safePath } from "@/lib/safe-path";
import { getSessionStatus } from "@/lib/session/server";

export const metadata: Metadata = { title: "Log in" };

export default async function LoginPage({ searchParams }: PageProps<"/login">) {
  const { next, reason } = await searchParams;
  const target = safePath(next);
  if ((await getSessionStatus()) === "active") redirect(target);
  return <AuthPage mode="login" next={target} ended={reason === "ended"} />;
}
