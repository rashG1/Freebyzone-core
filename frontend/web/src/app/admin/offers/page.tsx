import type { Metadata } from "next";
import { ReviewBoard, type ReviewItem } from "@/components/dashboard/review-board";
import { SearchForm } from "@/components/dashboard/search-form";
import { Pager } from "@/components/pager";
import { getOffers } from "@/lib/api/public";
import type { Offer } from "@/lib/api/types";
import { kindNames, stateNames } from "@/lib/looks";
import { availability, timing } from "@/lib/offer-text";
import { first, pageNumber, pathWith } from "@/lib/query";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "Offers" };

const itemOf = (offer: Offer): ReviewItem => ({
  id: offer.id,
  name: offer.title,
  columns: [offer.shopName, stateNames[offer.state], timing(offer)],
  facts: [
    { label: "Shop", text: offer.shopName, href: `/shops/${offer.shopId}` },
    { label: "What people get", text: offer.about },
    { label: "Conditions", text: offer.conditions },
    { label: "Kind", text: `${kindNames[offer.kind].name}. ${availability(offer)}` },
    { label: "Public page", text: "Open the offer page", href: `/offers/${offer.id}` },
  ],
  actions: [
    {
      method: "DELETE",
      path: `admin/offers/${offer.id}`,
      label: "Remove",
      result: "removed",
      look: "danger",
      warning: "Remove this offer? Codes that aren't used yet stop working. You can't undo this.",
    },
  ],
});

export default async function AdminOffersPage({ searchParams }: PageProps<"/admin/offers">) {
  await requireRole("/admin/offers", ["ADMIN"]);
  const query = await searchParams;
  const search = first(query.q).trim().slice(0, 80);
  const page = pageNumber(query.page);
  const offers = await getOffers({ search, page });

  return (
    <>
      <div className="flex flex-col gap-1">
        <h1 className="text-5xl">Offers</h1>
        <p>These offers are open or scheduled now.</p>
      </div>
      <SearchForm action="/admin/offers" label="Search shops and offers" placeholder="Coffee" value={search} />
      {offers.items.length === 0 && <p>No offers match.</p>}
      <ReviewBoard key={`${search} ${page}`} items={offers.items.map(itemOf)} columns={["Offer", "Shop", "Status", "When"]} />
      <Pager page={page} more={offers.more} link={(next) => pathWith("/admin/offers", { q: search, page: next })} />
    </>
  );
}
