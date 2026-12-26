import type { Metadata } from "next";
import Link from "next/link";
import { SampleNote } from "@/components/dashboard/sample-note";
import { TodayBoard } from "@/components/dashboard/today-board";
import { VisitsChart } from "@/components/dashboard/visits-chart";
import { dayLabel } from "@/lib/dates";
import { hasRole } from "@/lib/roles";
import { getShopOffers, visits } from "@/lib/sample/shop";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "My shop" };

export default async function ShopTodayPage() {
  const user = await requireRole("/shop", ["SHOP_OWNER", "SHOP_STAFF"]);
  const owner = hasRole(user.roles, ["SHOP_OWNER"]);
  const total = visits.reduce((sum, visit) => sum + visit.count, 0);

  return (
    <>
      <SampleNote />
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex flex-col gap-1">
          <h1 className="text-5xl">{dayLabel()}</h1>
          <p>Welcome, {user.name}. Your coffee offer is live until 5 PM.</p>
        </div>
        <div className="flex flex-wrap gap-2.5">
          <Link href="/shop/scan" className="btn border-2 border-ink">
            Scan a QR code
          </Link>
          {owner && (
            <Link href="/shop/offers/new" className="btn bg-lotus text-white">
              Create an offer
            </Link>
          )}
        </div>
      </div>
      <TodayBoard offers={getShopOffers()} canAddStock={owner}>
        <section className="flex flex-col gap-3 rounded-xl bg-tint p-5">
          <h2 className="text-3xl">2 to 5 PM is your quietest time</h2>
          <p className="text-[15px]">Visits from offers this week, {total} in total</p>
          <VisitsChart visits={visits} />
        </section>
      </TodayBoard>
    </>
  );
}
