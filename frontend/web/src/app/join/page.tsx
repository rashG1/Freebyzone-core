import type { Metadata } from "next";
import { redirect } from "next/navigation";
import { AuthPage } from "@/components/auth-page";
import { safePath } from "@/lib/safe-path";
import { getSessionStatus } from "@/lib/session/server";

export const metadata: Metadata = { title: "Join" };

export default async function JoinPage({ searchParams }: PageProps<"/join">) {
  const target = safePath((await searchParams).next);
  if ((await getSessionStatus()) === "active") redirect(target);
  return <AuthPage mode="join" next={target} />;
}
