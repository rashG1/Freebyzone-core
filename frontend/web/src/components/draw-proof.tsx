import type { Offer } from "@/lib/api/types";
import { whenLabel } from "@/lib/dates";
import { amount } from "@/lib/offer-text";

export function DrawProof({ offer }: { offer: Offer }) {
  if (offer.kind !== "DRAW") return null;
  return (
    <section className="flex flex-col gap-2 border-t border-line pt-4">
      <h2 className="text-3xl">A fair draw</h2>
      <p>
        Everyone has the same chance. Entering early or late makes no difference, and the shop can&apos;t choose who wins.
      </p>
      {offer.entryPrint ? (
        <>
          <p>
            {amount(offer.entries)} entries were locked before the winners were picked. This fingerprint of the entry list was
            published first, so nobody could add or remove an entry later.
          </p>
          <Code label="Entry list fingerprint" value={offer.entryPrint} />
        </>
      ) : (
        <p>When the draw closes, we lock the entry list and publish its fingerprint here, before any winner is picked.</p>
      )}
      {offer.drawSeed && offer.drawnAt && <Code label={`Random number used ${whenLabel(offer.drawnAt)}`} value={offer.drawSeed} />}
    </section>
  );
}

function Code({ label, value }: { label: string; value: string }) {
  return (
    <p className="rounded-md bg-tint p-3 text-sm">
      <span className="block font-semibold">{label}</span>
      <span className="break-all">{value}</span>
    </p>
  );
}
