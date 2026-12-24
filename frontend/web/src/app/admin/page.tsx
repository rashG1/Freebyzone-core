import type { Metadata } from "next";
import Link from "next/link";
import { getSummary } from "@/lib/api/admin";
import { dayLabel } from "@/lib/dates";
import { amount } from "@/lib/offer-text";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "Admin" };

export default async function AdminPage() {
  await requireRole("/admin", ["ADMIN"]);
  const summary = await getSummary();
  if (!summary) throw new Error("The admin numbers are not available");

  const waiting = [
    { count: summary.waitingShops, one: "shop is waiting", many: "shops are waiting", href: "/admin/shops", text: "A shop can't publish until you approve it." },
    { count: summary.waitingRooms, one: "room is waiting", many: "rooms are waiting", href: "/admin/rooms", text: "New rooms, and rooms that ask for another plan." },
  ];
  const numbers = [
    { value: summary.approvedShops, label: "approved shops" },
    { value: summary.openRooms, label: "open rooms" },
    { value: summary.liveOffers, label: "live offers" },
    { value: summary.claims, label: "claims in the last 7 days" },
    { value: summary.visits, label: "used in shops in the last 7 days" },
  ];

  return (
    <>
      <h1 className="text-5xl">{dayLabel()}</h1>
      <div className="grid gap-5 lg:grid-cols-2">
        {waiting.map(({ count, one, many, href, text }) => (
          <section key={href} className={`flex flex-col items-start gap-3 rounded-xl p-5 ${count > 0 ? "bg-ticket" : "bg-royal-tint"}`}>
            <h2 className="text-4xl">
              {amount(count)} {count === 1 ? one : many}
            </h2>
            <p>{text}</p>
            <Link href={href} className="btn mt-auto bg-ink text-white">
              {count > 0 ? "Review now" : "See the list"}
            </Link>
          </section>
        ))}
      </div>
      <section className="flex flex-col gap-4 rounded-xl bg-royal p-5 text-white">
        <h2 className="text-3xl">FreebyZone now</h2>
        <dl className="grid grid-cols-2 gap-5 lg:grid-cols-5">
          {numbers.map(({ value, label }) => (
            <div key={label} className="flex flex-col-reverse justify-end">
              <dt className="text-[15px]">{label}</dt>
              <dd className="font-display text-5xl font-bold leading-none">{amount(value)}</dd>
            </div>
          ))}
        </dl>
      </section>
    </>
  );
}
