import type { Metadata } from "next";
import { SampleNote } from "@/components/dashboard/sample-note";
import { Scanner } from "@/components/dashboard/scanner";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "Scan a QR code" };

export default async function ScanPage() {
  await requireRole("/shop/scan", ["SHOP_OWNER", "SHOP_STAFF"]);
  return (
    <div className="flex w-full max-w-md flex-col gap-5">
      <SampleNote />
      <Scanner />
    </div>
  );
}
