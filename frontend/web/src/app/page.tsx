import Link from "next/link";
import { OfferCard } from "@/components/offer-card";
import { getOffers } from "@/lib/offers";

const kinds = [
  { id: "", label: "All" },
  { id: "instant", label: "Claim now" },
  { id: "draw", label: "Draws" },
  { id: "open", label: "Discounts" },
];

const first = (value: string | string[] | undefined) => (typeof value === "string" ? value : "");

export default async function HomePage({ searchParams }: PageProps<"/">) {
  const query = await searchParams;
  const kind = first(query.kind);
  const search = first(query.q).slice(0, 80);
  const offers = await getOffers({ kind, search });

  const link = (id: string) => {
    const params = new URLSearchParams();
    if (search) params.set("q", search);
    if (id) params.set("kind", id);
    return params.size > 0 ? `/?${params}` : "/";
  };

  return (
    <>
      <section className="bg-lotus px-4 pb-8 pt-4 text-white">
        <div className="mx-auto flex max-w-6xl flex-col gap-5">
          <h1 className="text-5xl">Offers near Kandy today</h1>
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
              {kind && <input type="hidden" name="kind" value={kind} />}
              <button type="submit" className="btn bg-ticket text-ink">
                Search
              </button>
            </div>
          </form>
        </div>
      </section>
      <div className="mx-auto flex w-full max-w-6xl flex-col gap-6 px-4 py-6">
        <nav aria-label="Kind of offer" className="flex flex-wrap gap-2">
          {kinds.map(({ id, label }) => (
            <Link
              key={id}
              href={link(id)}
              scroll={false}
              aria-current={kind === id ? "true" : undefined}
              className={`flex min-h-11 items-center rounded-md border-2 border-ink px-4 text-[15px] font-semibold ${kind === id ? "bg-ink text-white" : ""}`}
            >
              {label}
            </Link>
          ))}
        </nav>
        {offers.length > 0 ? (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {offers.map((offer) => (
              <OfferCard key={offer.id} offer={offer} />
            ))}
          </div>
        ) : (
          <p>
            No offers match your search.{" "}
            <Link href="/" className="font-semibold text-link underline">
              See all offers
            </Link>
          </p>
        )}
      </div>
    </>
  );
}
