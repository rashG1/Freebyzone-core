import Link from "next/link";
import { OfferPicture } from "@/components/offer-picture";
import type { Offer } from "@/lib/api/types";
import { availability, timing } from "@/lib/offer-text";

export function OfferCard({ offer }: { offer: Offer }) {
  const over = offer.state === "SOLD_OUT" || offer.state === "CLOSED";
  return (
    <Link href={`/offers/${offer.id}`} className="flex flex-col overflow-hidden rounded-xl bg-tint">
      <OfferPicture offer={offer} sizes="(min-width: 1024px) 370px, (min-width: 640px) 50vw, 100vw" className={`aspect-[2/1] w-full ${over ? "grayscale" : ""}`} />
      <div className="flex flex-1 flex-col gap-1 p-4">
        <p className="text-sm text-muted">{offer.roomName ?? offer.shopName}</p>
        <h2 className="text-3xl wrap-anywhere">{offer.title}</h2>
        <p className="text-[15px]">{timing(offer)}</p>
        <p className={`mt-auto pt-2 font-bold ${over ? "text-muted" : "text-link"}`}>{availability(offer)}</p>
      </div>
    </Link>
  );
}
