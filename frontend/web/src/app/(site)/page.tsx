import Link from "next/link";
import { OfferList } from "@/components/offer-list";
import { RoomCard } from "@/components/room-card";
import { SectionTitle } from "@/components/section-title";
import { getOffers, getRooms } from "@/lib/api/public";
import { offerKinds } from "@/lib/api/types";
import { first, oneOf, pageNumber, pathWith } from "@/lib/query";

const filters = [
  { kind: undefined, label: "All" },
  { kind: "INSTANT", label: "Claim now" },
  { kind: "DRAW", label: "Draws" },
  { kind: "OPEN", label: "Discounts" },
] as const;

const ROOMS_SHOWN = 3;

export default async function HomePage({ searchParams }: PageProps<"/">) {
  const query = await searchParams;
  const kind = oneOf(query.kind, offerKinds);
  const search = first(query.q).trim().slice(0, 80);
  const page = pageNumber(query.page);
  const everything = !kind && !search && page === 0;
  const [offers, rooms] = await Promise.all([getOffers({ kind, search, page }), everything ? getRooms() : null]);
  const link = (values: object) => pathWith("/", { q: search, kind: kind?.toLowerCase(), ...values });

  return (
    <>
      <section className="bg-lotus px-4 pb-8 pt-4 text-white">
        <div className="mx-auto flex max-w-6xl flex-col gap-5">
          <h1 className="text-5xl">Today&apos;s offers from local shops</h1>
          <form action="/" role="search" className="flex max-w-xl flex-col gap-1.5">
            <label htmlFor="q" className="text-sm font-semibold">
              Search shops and offers
            </label>
            <div className="flex gap-2">
              <input
                id="q"
                name="q"
                type="search"
                defaultValue={search}
                maxLength={80}
                placeholder="Coffee, kottu, haircut"
                className="h-12 min-w-0 flex-1 rounded-md bg-white px-3.5 text-ink"
              />
              {kind && <input type="hidden" name="kind" value={kind.toLowerCase()} />}
              <button type="submit" className="btn bg-ticket text-ink">
                Search
              </button>
            </div>
          </form>
        </div>
      </section>
      <div className="mx-auto flex w-full max-w-page flex-col gap-6 px-4 py-6">
        <nav aria-label="Kind of offer" className="flex flex-wrap gap-2">
          {filters.map((filter) => (
            <Link
              key={filter.label}
              href={link({ kind: filter.kind?.toLowerCase() })}
              scroll={false}
              aria-current={kind === filter.kind ? "true" : undefined}
              className={`flex min-h-11 items-center rounded-md border-2 border-ink px-4 text-[15px] font-semibold ${kind === filter.kind ? "bg-ink text-white" : ""}`}
            >
              {filter.label}
            </Link>
          ))}
        </nav>
        {offers.items.length > 0 ? (
          <OfferList offers={offers} page={page} link={(next) => link({ page: next })} />
        ) : everything ? (
          <p>No offers are open right now. Shops add new ones every day, so come back soon.</p>
        ) : (
          <p>
            No offers match your search.{" "}
            <Link href="/" className="font-semibold text-link underline">
              See all offers
            </Link>
          </p>
        )}
        {rooms && rooms.items.length > 0 && (
          <section className="flex flex-col gap-4 pt-4">
            <SectionTitle title="Shops with their own room" href="/rooms" link="See all rooms" />
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {rooms.items.slice(0, ROOMS_SHOWN).map((room) => (
                <RoomCard key={room.link} room={room} />
              ))}
            </div>
          </section>
        )}
      </div>
      {everything && (
        <section className="mt-auto bg-ticket px-4 py-8">
          <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4">
            <div className="flex max-w-xl flex-col gap-2">
              <h2 className="text-4xl">Do you have a shop?</h2>
              <p>Publish free offers, fill your quiet hours and see who really visits.</p>
            </div>
            <Link href="/plans" className="btn bg-ink text-white">
              See the plans
            </Link>
          </div>
        </section>
      )}
    </>
  );
}
