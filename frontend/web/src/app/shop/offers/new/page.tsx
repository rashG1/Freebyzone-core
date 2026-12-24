import type { Metadata } from "next";
import { OfferForm } from "@/components/dashboard/offer-form";
import { getMyOffer, getPlaces, requireShop } from "@/lib/api/mine";
import { copyOf, emptyDraft } from "@/lib/offer-form";
import { first } from "@/lib/query";

export const metadata: Metadata = { title: "Create an offer" };

export default async function NewOfferPage({ searchParams }: PageProps<"/shop/offers/new">) {
  const shop = await requireShop("/shop/offers/new");
  const from = first((await searchParams).from);
  const [places, old] = await Promise.all([getPlaces(), from ? getMyOffer(from) : null]);
  const draft = old ? copyOf(old) : emptyDraft();
  const free = places.find((place) => place.liveOffers < place.plan.liveOffers);
  const wanted = places.find((place) => (place.roomId ?? "") === draft.roomId);
  const place = wanted && wanted.liveOffers < wanted.plan.liveOffers ? wanted : (free ?? wanted);
  const roomId = place?.roomId ?? "";

  return (
    <>
      <h1 className="text-5xl">Create an offer</h1>
      <OfferForm places={places} shopName={shop.name} draft={{ ...draft, roomId, imageId: roomId === draft.roomId ? draft.imageId : "" }} />
    </>
  );
}
