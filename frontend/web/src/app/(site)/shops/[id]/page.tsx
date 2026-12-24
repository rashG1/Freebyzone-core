import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { OfferList } from "@/components/offer-list";
import { getOffers, getShop } from "@/lib/api/public";
import { pageNumber, pathWith } from "@/lib/query";

export async function generateMetadata({ params }: PageProps<"/shops/[id]">): Promise<Metadata> {
  const shop = await getShop((await params).id);
  return shop ? { title: shop.name, description: shop.about } : {};
}

export default async function ShopPage({ params, searchParams }: PageProps<"/shops/[id]">) {
  const shop = await getShop((await params).id);
  if (!shop) notFound();
  const page = pageNumber((await searchParams).page);
  const offers = await getOffers({ shopId: shop.id, page });

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-6 px-4 py-8">
      <div className="flex max-w-2xl flex-col gap-2">
        <h1 className="text-5xl wrap-anywhere">{shop.name}</h1>
        <p className="wrap-anywhere">{shop.about}</p>
        <p className="text-muted">{shop.place}</p>
        <a href={`tel:${shop.phone}`} className="flex min-h-11 items-center self-start font-semibold text-link underline">
          Call {shop.phone}
        </a>
      </div>
      <h2 className="text-3xl">Offers in this shop</h2>
      {offers.items.length > 0 ? (
        <OfferList offers={offers} page={page} link={(next) => pathWith(`/shops/${shop.id}`, { page: next })} />
      ) : (
        <p>This shop has no open offers right now.</p>
      )}
    </div>
  );
}
