import type { Metadata } from "next";
import Link from "next/link";
import { Notice } from "@/components/dashboard/notice";
import { ShopForm } from "@/components/dashboard/shop-form";
import { getMyShop } from "@/lib/api/mine";
import type { Shop } from "@/lib/api/types";
import { requireSession } from "@/lib/session/server";
import { getUser } from "@/lib/session/user";

export const metadata: Metadata = { title: "Shop details" };

const texts = {
  NEW: { title: "Open your shop", submit: "Send for review" },
  PENDING: { title: "Shop details", submit: "Save changes" },
  REFUSED: { title: "Shop details", submit: "Save and send again" },
  APPROVED: { title: "Shop details", submit: "Save changes" },
  SUSPENDED: { title: "Shop details", submit: "" },
};

export default async function ShopDetailsPage() {
  await requireSession("/shop/details");
  const [shop, user] = await Promise.all([getMyShop(), getUser()]);
  const text = texts[shop?.status ?? "NEW"];

  return (
    <>
      <h1 className="text-5xl">{text.title}</h1>
      {!shop && <p className="max-w-xl">An admin checks every new shop. After that you can publish offers and ask for your own room.</p>}
      {shop && <Status shop={shop} />}
      {shop?.status !== "SUSPENDED" && <ShopForm key={shop?.status} shop={shop} submit={text.submit} phone={user?.phone} />}
    </>
  );
}

function Status({ shop }: { shop: Shop }) {
  switch (shop.status) {
    case "PENDING":
      return (
        <Notice title="We're checking your shop">
          <p>An admin will answer soon. You can still correct your details below.</p>
        </Notice>
      );
    case "REFUSED":
      return (
        <Notice title="We couldn't accept your shop yet" tone="problem">
          <p className="wrap-anywhere">{shop.reviewNote}</p>
          <p>Correct the details below and send them again.</p>
        </Notice>
      );
    case "SUSPENDED":
      return (
        <Notice title="Your shop is suspended" tone="problem">
          <p className="wrap-anywhere">{shop.reviewNote}</p>
          <p>Your offers are hidden, and claims can&apos;t be used until an admin opens your shop again.</p>
        </Notice>
      );
    case "APPROVED":
      return (
        <Notice title="Your shop is approved" tone="good">
          <p>
            You can{" "}
            <Link href="/shop/offers/new" className="font-semibold underline">
              create an offer
            </Link>{" "}
            or{" "}
            <Link href="/shop/rooms" className="font-semibold underline">
              ask for your own room
            </Link>
            .
          </p>
        </Notice>
      );
  }
}
