import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { ClaimButton } from "@/components/claim-button";
import { OfferArt } from "@/components/offer-art";
import { getOffer } from "@/lib/offers";

export async function generateMetadata({ params }: PageProps<"/offers/[id]">): Promise<Metadata> {
  const offer = await getOffer((await params).id);
  return offer ? { title: `${offer.title}, ${offer.shop.name}`, description: offer.summary } : {};
}

export default async function OfferPage({ params }: PageProps<"/offers/[id]">) {
  const offer = await getOffer((await params).id);
  if (!offer) notFound();

  return (
    <article className="mx-auto w-full max-w-5xl gap-8 md:grid md:grid-cols-2 md:px-4 md:py-8">
      <OfferArt art={offer.art} className="aspect-[2/1] w-full md:aspect-[4/3] md:rounded-xl" />
      <div className="flex flex-col gap-5 px-4 py-6 md:p-0">
        <div className="flex flex-col gap-2">
          <Link href={`/shops/${offer.shop.id}`} className="font-semibold text-link underline">
            {offer.shop.name}
          </Link>
          <h1 className="text-5xl">{offer.title}</h1>
          <p>{offer.summary}</p>
          <p className="flex flex-wrap justify-between gap-x-4">
            <strong>{offer.availability}</strong>
            <span>{offer.when}</span>
          </p>
        </div>
        {offer.kind !== "open" && (
          <ClaimButton offerId={offer.id} action={offer.kind === "draw" ? "enter the draw" : "claim this offer"} />
        )}
        <section className="flex flex-col gap-2">
          <h2 className="text-3xl">{offer.kind === "open" ? "Good to know" : "Before you claim"}</h2>
          <ul className="list-disc space-y-1.5 pl-5">
            {offer.conditions.map((condition) => (
              <li key={condition}>{condition}</li>
            ))}
          </ul>
        </section>
        <section className="border-t border-line pt-4">
          <h2 className="text-3xl">Where</h2>
          <p className="mt-2">
            {offer.shop.name}, {offer.shop.place}
          </p>
        </section>
      </div>
    </article>
  );
}
