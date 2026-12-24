import Link from "next/link";
import { ConfirmPrize } from "@/components/confirm-prize";
import { QrCode } from "@/components/qr-code";
import type { Claim } from "@/lib/api/types";
import { claimText, conditionList, showCode } from "@/lib/offer-text";

export function ClaimTicket({ claim }: { claim: Claim }) {
  const { title, text } = claimText(claim);
  const ready = claim.status === "RESERVED" && claim.code;
  const lively = ready || claim.status === "WON";

  return (
    <article className={`flex flex-col gap-5 rounded-xl p-5 sm:flex-row ${lively ? "bg-ticket" : "bg-tint"}`}>
      {ready && claim.code && (
        <div className="mx-auto flex w-full max-w-60 shrink-0 flex-col gap-2 text-center sm:mx-0 sm:w-48">
          <QrCode text={claim.code} label={`QR code for ${claim.title}`} />
          <p>
            <span className="block text-sm">Or read out this code</span>
            <strong className="text-2xl tracking-widest">{showCode(claim.code)}</strong>
          </p>
        </div>
      )}
      <div className="flex min-w-0 flex-1 flex-col gap-2">
        <h2 className="text-3xl wrap-anywhere">
          <Link href={`/offers/${claim.offerId}`}>{claim.title}</Link>
        </h2>
        <p className="text-[15px] wrap-anywhere">
          <Link href={`/shops/${claim.shopId}`} className="font-semibold underline">
            {claim.shopName}
          </Link>
          , {claim.shopPlace}
        </p>
        <p>
          <strong>{/[.!?]$/.test(title) ? title : `${title}.`}</strong> {text}
        </p>
        {ready && (
          <ul className="list-disc space-y-1 pl-5 text-[15px] wrap-anywhere">
            {conditionList(claim.conditions).map((condition) => (
              <li key={condition}>{condition}</li>
            ))}
          </ul>
        )}
        {claim.status === "WON" && <ConfirmPrize offerId={claim.offerId} />}
        {claim.status === "NOT_SELECTED" && (
          <Link href="/" className="flex min-h-11 items-center self-start font-semibold text-link underline">
            See offers you can claim now
          </Link>
        )}
      </div>
    </article>
  );
}
