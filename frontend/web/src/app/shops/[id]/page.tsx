import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { OfferCard } from "@/components/offer-card";
import { getOffers, getShop } from "@/lib/offers";

export async function generateMetadata({ params }: PageProps<"/shops/[id]">): Promise<Metadata> {
  const shop = await getShop((await params).id);
  return shop ? { title: shop.name, description: shop.about } : {};
}

export default async function ShopPage({ params }: PageProps<"/shops/[id]">) {
  const shop = await getShop((await params).id);
  if (!shop) notFound();
  const offers = await getOffers({ shopId: shop.id });

  return (
    <div className="mx-auto w-full flex max-w-6xl flex-col gap-6 px-4 py-8">
      <div className="flex flex-col gap-2">
        <h1 className="text-5xl">{shop.name}</h1>
        <p>{shop.about}</p>
        <p className="text-muted">{shop.place}</p>
      </div>
      <h2 className="text-3xl">Offers in this shop</h2>
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {offers.map((offer) => (
          <OfferCard key={offer.id} offer={offer} />
        ))}
      </div>
    </div>
  );
}
