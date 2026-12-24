import type { ReactNode } from "react";
import { DashboardFrame } from "@/components/dashboard/dashboard-frame";
import { getMyShop } from "@/lib/api/mine";
import { getSessionStatus } from "@/lib/session/server";

const approvedLinks = [
  { href: "/shop", label: "Today" },
  { href: "/shop/offers/new", label: "Create an offer" },
  { href: "/shop/scan", label: "Scan a QR code" },
  { href: "/shop/rooms", label: "My rooms" },
];

export default async function ShopLayout({ children }: { children: ReactNode }) {
  const shop = (await getSessionStatus()) === "active" ? await getMyShop() : null;
  const approved = shop?.status === "APPROVED";
  const links = [
    ...(approved ? approvedLinks : []),
    { href: "/shop/details", label: "Shop details" },
    approved ? { href: `/shops/${shop.id}`, label: "See my public page" } : { href: "/plans", label: "How it works" },
  ];
  return (
    <DashboardFrame tone="shop" name={shop?.name ?? "My shop"} links={links}>
      {children}
    </DashboardFrame>
  );
}
