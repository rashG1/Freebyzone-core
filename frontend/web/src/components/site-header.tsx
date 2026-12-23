"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useState } from "react";
import { useSession } from "@/components/session-provider";
import { postAuth } from "@/lib/api-client";

export function SiteHeader() {
  const { signedIn } = useSession();
  const pathname = usePathname();
  const [leaving, setLeaving] = useState(false);
  const next = pathname === "/" || pathname === "/login" || pathname === "/join" ? "" : `?${new URLSearchParams({ next: pathname })}`;

  async function logout() {
    setLeaving(true);
    const problem = await postAuth("logout");
    if (problem) setLeaving(false);
    else window.location.replace("/");
  }

  return (
    <header className="bg-lotus px-4 py-3 text-white">
      <div className="mx-auto flex max-w-6xl items-center justify-between gap-3">
        <Link href="/" className="font-display text-3xl font-extrabold leading-none">
          FreebyZone
        </Link>
        <nav aria-label="Main" className="flex items-center gap-1 text-[15px]">
          <Link href="/claims" className="px-2.5 py-2.5 font-semibold">
            My claims
          </Link>
          {signedIn ? (
            <button type="button" onClick={logout} disabled={leaving} className="min-h-11 rounded-md border-2 border-white px-4 font-bold">
              Log out
            </button>
          ) : (
            <Link href={`/login${next}`} className="flex min-h-11 items-center rounded-md bg-white px-4 font-bold text-ink">
              Log in
            </Link>
          )}
        </nav>
      </div>
    </header>
  );
}
