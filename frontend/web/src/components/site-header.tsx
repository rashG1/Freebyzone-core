"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { LogoutButton } from "@/components/logout-button";
import { useSession } from "@/components/session-provider";

export function SiteHeader() {
  const { signedIn, areas } = useSession();
  const pathname = usePathname();
  const next = pathname === "/" || pathname === "/login" || pathname === "/join" ? "" : `?${new URLSearchParams({ next: pathname })}`;
  const links = [{ href: "/rooms", label: "Rooms" }, { href: "/claims", label: "My claims" }, ...(signedIn ? areas : [])];

  return (
    <header className="bg-lotus px-4 py-3 text-white">
      <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-x-3 gap-y-1">
        <Link href="/" className="font-display text-3xl font-extrabold leading-none">
          FreebyZone
        </Link>
        <nav aria-label="Main" className="flex flex-wrap items-center gap-1 text-[15px]">
          {links.map(({ href, label }) => (
            <Link key={href} href={href} className="px-2.5 py-2.5 font-semibold">
              {label}
            </Link>
          ))}
          {signedIn ? (
            <LogoutButton />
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
