import Link from "next/link";
import { AddItems } from "@/components/dashboard/add-items";
import type { MyOffer } from "@/lib/api/types";
import { amount, timing } from "@/lib/offer-text";

export function offerNumbers({ offer, claimed, used }: MyOffer) {
  if (offer.kind === "OPEN") return [];
  if (offer.kind === "DRAW" && !offer.drawnAt) {
    return [
      { value: offer.entries ?? 0, label: "entered" },
      { value: offer.stock ?? 0, label: "prizes" },
    ];
  }
  return [
    { value: claimed, label: offer.kind === "DRAW" ? "prizes confirmed" : "claimed" },
    { value: used, label: "used in the shop" },
    ...(offer.kind === "INSTANT" ? [{ value: offer.remaining ?? 0, label: "left" }] : []),
  ];
}

export function LiveOffer({ mine }: { mine: MyOffer }) {
  const { offer } = mine;
  const numbers = offerNumbers(mine);
  return (
    <section className="flex flex-col gap-4 rounded-xl bg-ticket p-5">
      <div className="flex flex-col gap-1">
        <h2 className="text-3xl wrap-anywhere">
          <Link href={`/shop/offers/${offer.id}`}>{offer.title}</Link>
        </h2>
        <p className="text-[15px]">{timing(offer)}</p>
      </div>
      {numbers.length > 0 ? (
        <dl className="grid grid-cols-3 gap-3">
          {numbers.map(({ value, label }) => (
            <div key={label} className="flex flex-col-reverse justify-end">
              <dt className="text-[15px]">{label}</dt>
              <dd className="font-display text-5xl font-bold leading-none">{amount(value)}</dd>
            </div>
          ))}
        </dl>
      ) : (
        <p>Open to everyone. People show the offer page when they pay.</p>
      )}
      <div className="mt-auto">{offer.kind === "INSTANT" && <AddItems mine={mine} />}</div>
    </section>
  );
}
