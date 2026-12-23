"use client";

import Link from "next/link";
import { JoinForm } from "@/components/join-form";
import { LoginForm } from "@/components/login-form";

type AuthPageProps = { mode: "login" | "join"; next: string; ended?: boolean };

export function AuthPage({ mode, next, ended = false }: AuthPageProps) {
  const query = next === "/" ? "" : `?${new URLSearchParams({ next })}`;
  const goNext = (home = "/") => window.location.replace(next === "/" ? home : next);
  const tab = (active: boolean) =>
    `flex min-h-13 items-center justify-center font-bold ${active ? "bg-white" : "bg-line"}`;

  return (
    <div className="flex-1 bg-lotus px-4 py-8">
      <div className="mx-auto max-w-md overflow-hidden rounded-xl bg-white">
        <nav aria-label="Join or log in" className="grid grid-cols-2">
          <Link href={`/join${query}`} replace aria-current={mode === "join" ? "page" : undefined} className={tab(mode === "join")}>
            Join
          </Link>
          <Link href={`/login${query}`} replace aria-current={mode === "login" ? "page" : undefined} className={tab(mode === "login")}>
            Log in
          </Link>
        </nav>
        <div className="flex flex-col gap-4 p-5">
          <h1 className="text-4xl">{mode === "login" ? "Welcome back" : "Start with your phone"}</h1>
          {ended && <p className="rounded-md bg-info-tint p-3">Your login has ended. Log in to carry on.</p>}
          {mode === "login" ? <LoginForm onSuccess={goNext} /> : <JoinForm onSuccess={() => goNext()} />}
        </div>
      </div>
    </div>
  );
}
