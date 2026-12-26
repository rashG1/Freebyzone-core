"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

export type NavLink = { href: string; label: string };

export function DashboardNav({ label, links }: { label: string; links: NavLink[] }) {
  const pathname = usePathname();
  return (
    <nav aria-label={label} className="flex flex-wrap gap-1 md:flex-col">
      {links.map(({ href, label: text }) => {
        const current = pathname === href;
        return (
          <Link
            key={href}
            href={href}
            aria-current={current ? "page" : undefined}
            className={`flex min-h-11 items-center rounded-md px-3 ${current ? "bg-white font-bold text-ink" : "font-semibold"}`}
          >
            {text}
          </Link>
        );
      })}
    </nav>
  );
}
