import { OfferCard } from "@/components/offer-card";
import { Pager } from "@/components/pager";
import type { Offer } from "@/lib/api/types";

type OfferListProps = { offers: { items: Offer[]; more: boolean }; page?: number; link?: (page: number) => string };

export function OfferList({ offers, page = 0, link }: OfferListProps) {
  return (
    <>
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {offers.items.map((offer) => (
          <OfferCard key={offer.id} offer={offer} />
        ))}
      </div>
      {link && <Pager page={page} more={offers.more} link={link} />}
    </>
  );
}
