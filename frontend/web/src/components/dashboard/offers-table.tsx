import Link from "next/link";
import type { MyOffer } from "@/lib/api/types";
import { stateNames } from "@/lib/looks";
import { amount, timing } from "@/lib/offer-text";

export function OffersTable({ offers }: { offers: MyOffer[] }) {
  return (
    <div className="overflow-x-auto" tabIndex={0} role="region" aria-label="Your offers">
      <table className="w-full min-w-[640px] text-left">
        <thead>
          <tr className="border-b border-line">
            <th scope="col" className="py-3 pr-3">Offer</th>
            <th scope="col" className="py-3 pr-3">Status</th>
            <th scope="col" className="py-3 pr-3">When</th>
            <th scope="col" className="py-3 pr-3 text-right">Claimed</th>
            <th scope="col" className="py-3 text-right">Used</th>
          </tr>
        </thead>
        <tbody>
          {offers.map(({ offer, claimed, used }) => (
            <tr key={offer.id} className="border-b border-line last:border-0">
              <th scope="row" className="max-w-72 py-1 pr-3">
                <Link href={`/shop/offers/${offer.id}`} className="flex min-h-11 items-center text-link underline wrap-anywhere">
                  {offer.title}
                </Link>
              </th>
              <td className={`py-1 pr-3 ${offer.state === "LIVE" ? "font-bold text-info" : ""}`}>{stateNames[offer.state]}</td>
              <td className="py-1 pr-3">{timing(offer)}</td>
              <td className="py-1 pr-3 text-right">{offer.stock === null ? "No limit" : `${amount(claimed)} of ${amount(offer.stock)}`}</td>
              <td className="py-1 text-right">{amount(used)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
