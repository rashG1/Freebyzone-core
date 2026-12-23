import type { Metadata } from "next";
import Link from "next/link";
import { requireSession } from "@/lib/session/server";

export const metadata: Metadata = { title: "My claims" };

export default async function ClaimsPage() {
  await requireSession("/claims");
  return (
    <div className="mx-auto w-full flex max-w-3xl flex-col items-start gap-4 px-4 py-8">
      <h1 className="text-5xl">My claims</h1>
      <p>You have no claims yet. When you claim an offer, its QR code will be here.</p>
      <Link href="/" className="btn bg-lotus text-white">
        Find an offer
      </Link>
    </div>
  );
}
