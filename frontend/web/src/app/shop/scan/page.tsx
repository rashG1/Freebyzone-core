import type { Metadata } from "next";
import { Scanner } from "@/components/dashboard/scanner";
import { requireShop } from "@/lib/api/mine";

export const metadata: Metadata = { title: "Scan a QR code" };

export default async function ScanPage() {
  await requireShop("/shop/scan");
  return (
    <div className="w-full max-w-md">
      <Scanner />
    </div>
  );
}
