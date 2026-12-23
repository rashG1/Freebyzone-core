import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { ClaimPanel } from "@/components/claim-panel";
import { DrawProof } from "@/components/draw-proof";
import { OfferList } from "@/components/offer-list";
import { OfferPicture } from "@/components/offer-picture";
import { getClaimAnswer } from "@/lib/api/mine";
import { getOffer, getSimilarOffers } from "@/lib/api/public";
import { currentTime, whenLabel } from "@/lib/dates";
import { availability, conditionList, timing } from "@/lib/offer-text";
import { getSessionStatus } from "@/lib/session/server";

export async function generateMetadata({ params }: PageProps<"/offers/[id]">): Promise<Metadata> {
  const offer = await getOffer((await params).id);
  return offer ? { title: `${offer.title}, ${offer.shopName}`, description: offer.about } : {};
}

export default async function OfferPage({ params }: PageProps<"/offers/[id]">) {
  const offer = await getOffer((await params).id);
  if (!offer) notFound();
  const signedIn = (await getSessionStatus()) === "active";
  const [answer, similar] = await Promise.all([
    signedIn && offer.kind !== "OPEN" ? getClaimAnswer(offer.id) : null,
    getSimilarOffers(offer),
  ]);

  return (
    <>
      <article className="mx-auto w-full max-w-5xl gap-8 md:grid md:grid-cols-2 md:px-4 md:py-8">
        <OfferPicture offer={offer} sizes="(min-width: 768px) 500px, 100vw" className="aspect-[2/1] w-full md:aspect-[4/3] md:rounded-xl" />
        <div className="flex flex-col gap-5 px-4 py-6 md:p-0">
          <div className="flex flex-col gap-2">
            <Link href={offer.roomLink ? `/rooms/${offer.roomLink}` : `/shops/${offer.shopId}`} className="font-semibold text-link underline">
              {offer.roomName ?? offer.shopName}
            </Link>
            <h1 className="text-5xl wrap-anywhere">{offer.title}</h1>
            <p className="wrap-anywhere">{offer.about}</p>
            <p className="flex flex-wrap justify-between gap-x-4">
              <strong>{availability(offer)}</strong>
              <span>{timing(offer)}</span>
            </p>
          </div>
          <ClaimPanel key={answer?.state} offer={offer} serverNow={currentTime()} firstAnswer={answer} />
          <section className="flex flex-col gap-2">
            <h2 className="text-3xl">{offer.kind === "OPEN" ? "Good to know" : "Before you claim"}</h2>
            <ul className="list-disc space-y-1.5 pl-5 wrap-anywhere">
              {conditionList(offer.conditions).map((condition) => (
                <li key={condition}>{condition}</li>
              ))}
              {offer.kind !== "OPEN" && <li>One for each verified phone number.</li>}
              {offer.resultsAt && <li>Results: {whenLabel(offer.resultsAt)}.</li>}
              <li>Use it before {whenLabel(offer.useUntil)}.</li>
            </ul>
          </section>
          <DrawProof offer={offer} />
          <section className="border-t border-line pt-4">
            <h2 className="text-3xl">Where</h2>
            <p className="mt-2 wrap-anywhere">
              <Link href={`/shops/${offer.shopId}`} className="font-semibold text-link underline">
                {offer.shopName}
              </Link>
              , {offer.shopPlace}
            </p>
          </section>
        </div>
      </article>
      {similar.length > 0 && (
        <section className="mx-auto flex w-full max-w-5xl flex-col gap-4 px-4 pb-8">
          <h2 className="text-3xl">More offers open now</h2>
          <OfferList offers={{ items: similar, more: false }} />
        </section>
      )}
    </>
  );
}
