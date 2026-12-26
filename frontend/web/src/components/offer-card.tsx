import Link from "next/link";
import { OfferArt } from "@/components/offer-art";
import type { Offer, Shop } from "@/lib/offers";

export function OfferCard({ offer }: { offer: Offer & { shop: Shop } }) {
  return (
    <Link href={`/offers/${offer.id}`} className="flex flex-col overflow-hidden rounded-xl bg-tint">
      <OfferArt art={offer.art} className="aspect-[2/1] w-full" />
      <div className="flex flex-1 flex-col gap-1 p-4">
        <p className="text-sm text-muted">{offer.shop.name}</p>
        <h2 className="text-3xl">{offer.title}</h2>
        <p className="text-[15px]">{offer.when}</p>
        <p className="mt-auto pt-2 font-bold text-link">{offer.availability}</p>
      </div>
    </Link>
  );
}
