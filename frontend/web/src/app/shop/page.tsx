import type { Metadata } from "next";
import Link from "next/link";
import { LiveOffer } from "@/components/dashboard/live-offer";
import { OffersTable } from "@/components/dashboard/offers-table";
import { VisitsChart } from "@/components/dashboard/visits-chart";
import { Pager } from "@/components/pager";
import { getMyOffers, getVisits, requireShop } from "@/lib/api/mine";
import { dayLabel } from "@/lib/dates";
import { amount } from "@/lib/offer-text";
import { pageNumber, pathWith } from "@/lib/query";

export const metadata: Metadata = { title: "My shop" };

const LIVE_SHOWN = 3;

export default async function ShopTodayPage({ searchParams }: PageProps<"/shop">) {
  await requireShop("/shop");
  const page = pageNumber((await searchParams).page);
  const [offers, visits] = await Promise.all([getMyOffers(page), getVisits()]);
  const live = offers.items.filter(({ offer }) => offer.state === "LIVE" || offer.state === "SOLD_OUT").slice(0, LIVE_SHOWN);
  const total = visits.reduce((sum, item) => sum + item.visits, 0);

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-5xl">{dayLabel()}</h1>
        <div className="flex flex-wrap gap-2.5">
          <Link href="/shop/scan" className="btn border-2 border-ink">
            Scan a QR code
          </Link>
          <Link href="/shop/offers/new" className="btn bg-lotus text-white">
            Create an offer
          </Link>
        </div>
      </div>
      <div className="grid gap-5 xl:grid-cols-2">
        {live.map((mine) => (
          <LiveOffer key={mine.offer.id} mine={mine} />
        ))}
        {live.length === 0 && (
          <section className="flex flex-col items-start gap-3 rounded-xl bg-ticket p-5">
            <h2 className="text-3xl">No offer is live</h2>
            <p>Which hours are quiet in your shop? A small free offer then can fill them.</p>
            <Link href="/shop/offers/new" className="btn mt-auto bg-ink text-white">
              Create an offer
            </Link>
          </section>
        )}
        <section className="flex flex-col gap-3 rounded-xl bg-tint p-5">
          <h2 className="text-3xl">{total === 1 ? "1 visit" : `${amount(total)} visits`} from offers</h2>
          <p className="text-[15px]">QR codes used in your shop in the last {visits.length} days</p>
          <VisitsChart visits={visits} />
        </section>
      </div>
      <section className="flex flex-col gap-2">
        <h2 className="text-3xl">Your offers</h2>
        {offers.items.length > 0 ? <OffersTable offers={offers.items} /> : <p>You haven&apos;t published an offer yet.</p>}
        <Pager page={page} more={offers.more} link={(next) => pathWith("/shop", { page: next })} />
      </section>
    </>
  );
}
