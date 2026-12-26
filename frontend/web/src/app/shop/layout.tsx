import type { ReactNode } from "react";
import { DashboardFrame } from "@/components/dashboard/dashboard-frame";
import { hasRole } from "@/lib/roles";
import { shop } from "@/lib/sample/shop";
import { getUser } from "@/lib/session/user";

export default async function ShopLayout({ children }: { children: ReactNode }) {
  const user = await getUser();
  const links = [
    { href: "/shop", label: "Today" },
    ...(hasRole(user?.roles ?? [], ["SHOP_OWNER"]) ? [{ href: "/shop/offers/new", label: "Create an offer" }] : []),
    { href: "/shop/scan", label: "Scan a QR code" },
    { href: `/shops/${shop.id}`, label: "My room" },
  ];
  return (
    <DashboardFrame tone="shop" name={shop.name} links={links}>
      {children}
    </DashboardFrame>
  );
}
