import type { Metadata } from "next";
import Link from "next/link";
import { PlanPoints } from "@/components/plan-list";
import { getPlans } from "@/lib/api/public";

export const metadata: Metadata = { title: "For shops", description: "Publish offers on FreebyZone, free or in your own room." };

const steps = [
  { title: "Tell us about your shop", text: "An admin checks every shop before it can publish, so customers can trust the offers." },
  { title: "Publish on the common dashboard", text: "It's free. Set how many items you give and when the offer opens." },
  { title: "Ask for your own room", text: "Choose a plan. An admin reviews the request, and then you run the room yourself." },
];

const looks = ["bg-tint", "bg-ticket", "bg-lotus-dark text-white"];

export default async function PlansPage() {
  const plans = Object.entries(await getPlans());

  return (
    <>
      <section className="bg-lotus px-4 py-10 text-white">
        <div className="mx-auto flex max-w-6xl flex-col items-start gap-4">
          <h1 className="max-w-2xl text-6xl">Bring people into your shop</h1>
          <p className="max-w-xl">Give something free or at a discount. Customers claim it here and use it in your shop with a QR code.</p>
          <Link href="/shop" className="btn bg-ticket text-ink">
            Open your shop
          </Link>
        </div>
      </section>
      <div className="mx-auto flex w-full max-w-page flex-col gap-10 px-4 py-10">
        <section className="flex flex-col gap-4">
          <h2 className="text-4xl">Choose what fits you</h2>
          <div className="grid gap-4 lg:grid-cols-3">
            {plans.map(([code, plan], index) => (
              <article key={code} className={`flex flex-col gap-4 rounded-xl p-5 ${looks[index % looks.length]}`}>
                <h3 className="font-display text-4xl font-bold leading-none">{plan.name}</h3>
                <PlanPoints plan={plan} />
              </article>
            ))}
          </div>
          <p className="max-w-3xl">A plan never changes who gets an offer or wins a draw. Every customer has the same chance in every shop.</p>
        </section>
        <section className="flex flex-col gap-4">
          <h2 className="text-4xl">How it works</h2>
          <ol className="grid gap-6 md:grid-cols-3">
            {steps.map(({ title, text }) => (
              <li key={title} className="flex flex-col gap-1.5 border-t-4 border-lotus pt-3">
                <h3 className="font-bold">{title}</h3>
                <p>{text}</p>
              </li>
            ))}
          </ol>
        </section>
      </div>
    </>
  );
}
