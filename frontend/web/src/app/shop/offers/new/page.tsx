import type { Metadata } from "next";
import { OfferForm } from "@/components/dashboard/offer-form";
import { SampleNote } from "@/components/dashboard/sample-note";
import { localDayAt } from "@/lib/dates";
import { shop } from "@/lib/sample/shop";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "Create an offer" };

export default async function NewOfferPage() {
  await requireRole("/shop/offers/new", ["SHOP_OWNER"]);
  return (
    <>
      <SampleNote />
      <h1 className="text-5xl">Create an offer</h1>
      <OfferForm shopName={shop.name} opens={localDayAt(1, "14:00")} closes={localDayAt(1, "17:00")} />
    </>
  );
}
