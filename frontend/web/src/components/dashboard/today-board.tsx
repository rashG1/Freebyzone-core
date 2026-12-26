"use client";

import { useState, type ReactNode } from "react";

type ShopOffer = { name: string; status: string; when: string; claimed: string; used: string };
type TodayBoardProps = { offers: ShopOffer[]; canAddStock: boolean; children: ReactNode };

const CLAIMED = 13;
const USED = 9;
const FIRST_STOCK = 20;

export function TodayBoard({ offers, canAddStock, children }: TodayBoardProps) {
  const [stock, setStock] = useState(FIRST_STOCK);
  const live = { name: "Free coffee, 2 to 5 PM", status: "Live", when: "Today until 5 PM", claimed: `${CLAIMED} of ${stock}`, used: `${USED}` };
  const numbers = [
    { value: CLAIMED, label: "claimed" },
    { value: USED, label: "used in the shop" },
    { value: stock - CLAIMED, label: "left" },
  ];

  return (
    <>
      <div className="grid gap-5 xl:grid-cols-2">
        <section className="flex flex-col gap-4 rounded-xl bg-ticket p-5">
          <h2 className="text-3xl">{live.name}</h2>
          <dl className="grid grid-cols-3 gap-3" aria-live="polite">
            {numbers.map(({ value, label }) => (
              <div key={label} className="flex flex-col-reverse justify-end">
                <dt className="text-[15px]">{label}</dt>
                <dd className="font-display text-6xl font-bold leading-none">{value}</dd>
              </div>
            ))}
          </dl>
          {canAddStock && (
            <div className="mt-auto flex flex-wrap items-center gap-3">
              <button type="button" onClick={() => setStock(stock + 5)} className="btn bg-ink text-white">
                Add 5 more
              </button>
              <p className="flex-1 basis-48 text-sm">You can add stock to a live offer, never take it away.</p>
            </div>
          )}
        </section>
        {children}
      </div>
      <section className="flex flex-col gap-2">
        <h2 className="text-3xl">Your offers</h2>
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
              {[live, ...offers].map((offer) => (
                <tr key={offer.name} className="border-b border-line last:border-0">
                  <th scope="row" className="py-3 pr-3">{offer.name}</th>
                  <td className={`py-3 pr-3 ${offer.status === "Live" ? "font-bold text-info" : ""}`}>{offer.status}</td>
                  <td className="py-3 pr-3">{offer.when}</td>
                  <td className="py-3 pr-3 text-right">{offer.claimed}</td>
                  <td className="py-3 text-right">{offer.used}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </>
  );
}
