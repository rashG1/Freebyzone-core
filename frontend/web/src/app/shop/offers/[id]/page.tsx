import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { ConfirmButton } from "@/components/confirm-button";
import { offerNumbers } from "@/components/dashboard/live-offer";
import { OfferForm } from "@/components/dashboard/offer-form";
import { getMyOffer, getPlaces, requireShop } from "@/lib/api/mine";
import { stateNames } from "@/lib/looks";
import { draftOf } from "@/lib/offer-form";
import { amount, timing } from "@/lib/offer-text";

export const metadata: Metadata = { title: "Offer" };

export default async function ShopOfferPage({ params }: PageProps<"/shop/offers/[id]">) {
  const { id } = await params;
  const shop = await requireShop(`/shop/offers/${id}`);
  const [mine, places] = await Promise.all([getMyOffer(id), getPlaces()]);
  if (!mine) notFound();
  const { offer } = mine;
  const numbers = offerNumbers(mine);
  const place = places.find((item) => item.roomId === mine.roomId) ?? places[0];

  return (
    <>
      <div className="flex flex-col gap-1">
        <h1 className="text-5xl wrap-anywhere">{offer.title}</h1>
        <p>
          <strong>{stateNames[offer.state]}.</strong> {timing(offer)}.
        </p>
      </div>
      {numbers.length > 0 && (
        <dl className="grid max-w-2xl grid-cols-2 gap-4 rounded-xl bg-ticket p-5 sm:grid-cols-3">
          {numbers.map(({ value, label }) => (
            <div key={label} className="flex flex-col-reverse justify-end">
              <dt className="text-[15px]">{label}</dt>
              <dd className="font-display text-5xl font-bold leading-none">{amount(value)}</dd>
            </div>
          ))}
        </dl>
      )}
      <div className="flex flex-wrap gap-2.5">
        <Link href={`/offers/${offer.id}`} className="btn border-2 border-ink">
          See the public page
        </Link>
        <Link href={`/shop/offers/new?from=${offer.id}`} className="btn border-2 border-ink">
          Publish it again
        </Link>
      </div>
      {offer.state !== "CLOSED" && place && (
        <OfferForm
          key={`${offer.stock} ${offer.closesAt}`}
          offerId={offer.id}
          places={[place]}
          shopName={shop.name}
          draft={{ ...draftOf(mine), roomId: place.roomId ?? "" }}
          live={offer.state !== "UPCOMING"}
        />
      )}
      <section className="flex max-w-xl flex-col gap-3 border-t border-line pt-5">
        <h2 className="text-3xl">Remove this offer</h2>
        <p>It disappears for customers, and codes that aren&apos;t used yet stop working.</p>
        <ConfirmButton
          label="Remove offer"
          question={`Remove "${offer.title}"? You can't undo this.`}
          yes="Yes, remove it"
          path={`offers/${offer.id}`}
          next="/shop"
        />
      </section>
    </>
  );
}
