import type { ReactNode } from "react";
import { DashboardFrame } from "@/components/dashboard/dashboard-frame";

const links = [
  { href: "/admin", label: "Overview" },
  { href: "/admin/shops", label: "Shops" },
  { href: "/admin/rooms", label: "Rooms" },
  { href: "/admin/offers", label: "Offers" },
  { href: "/admin/users", label: "People" },
  { href: "/", label: "Open the public site" },
];

export default function AdminLayout({ children }: { children: ReactNode }) {
  return (
    <DashboardFrame tone="admin" name="Admin" links={links}>
      {children}
    </DashboardFrame>
  );
}
