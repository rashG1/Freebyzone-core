import type { ReactNode } from "react";
import { DashboardFrame } from "@/components/dashboard/dashboard-frame";

const links = [
  { href: "/admin", label: "Approve shops" },
  { href: "/admin/accounts", label: "Review accounts" },
  { href: "/admin/owners", label: "Add a shop owner" },
  { href: "/", label: "Open the public site" },
];

export default function AdminLayout({ children }: { children: ReactNode }) {
  return (
    <DashboardFrame tone="admin" name="Admin" links={links}>
      {children}
    </DashboardFrame>
  );
}
