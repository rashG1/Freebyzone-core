import Link from "next/link";
import type { ReactNode } from "react";
import { DashboardNav, type NavLink } from "@/components/dashboard/dashboard-nav";
import { LogoutButton } from "@/components/logout-button";

type DashboardFrameProps = { tone: "shop" | "admin"; name: string; links: NavLink[]; children: ReactNode };

export function DashboardFrame({ tone, name, links, children }: DashboardFrameProps) {
  return (
    <div className="flex flex-1 flex-col md:flex-row">
      <aside
        className={`flex flex-wrap items-center justify-between gap-x-4 gap-y-3 p-4 text-white md:w-60 md:shrink-0 md:flex-col md:flex-nowrap md:items-stretch md:justify-start md:gap-6 md:py-6 ${tone === "shop" ? "bg-lotus-dark" : "bg-royal"}`}
      >
        <div>
          <Link href="/" className="font-display text-3xl font-extrabold leading-none">
            FreebyZone
          </Link>
          <p className="mt-1 text-[15px]">{name}</p>
        </div>
        <LogoutButton className="md:order-last md:self-start" />
        <div className="w-full">
          <DashboardNav label={name} links={links} />
        </div>
      </aside>
      <main className="flex min-w-0 flex-1 flex-col gap-6 px-4 py-6 md:px-8 md:py-7">{children}</main>
    </div>
  );
}
