import type { Metadata } from "next";
import { ShopOwnerForm } from "@/components/dashboard/shop-owner-form";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "Add a shop owner" };

export default async function ShopOwnersPage() {
  await requireRole("/admin/owners", ["ADMIN"]);
  return (
    <>
      <div className="flex flex-col gap-1">
        <h1 className="text-5xl">Add a shop owner</h1>
        <p>The person must join FreebyZone with this phone number first.</p>
      </div>
      <ShopOwnerForm />
    </>
  );
}
