import type { Metadata } from "next";
import Link from "next/link";
import { ClaimTicket } from "@/components/claim-ticket";
import { Pager } from "@/components/pager";
import { getMyClaims } from "@/lib/api/mine";
import { pageNumber, pathWith } from "@/lib/query";
import { requireSession } from "@/lib/session/server";

export const metadata: Metadata = { title: "My claims" };

export default async function ClaimsPage({ searchParams }: PageProps<"/claims">) {
  await requireSession("/claims");
  const page = pageNumber((await searchParams).page);
  const claims = await getMyClaims(page);

  return (
    <div className="mx-auto flex w-full max-w-3xl flex-col gap-5 px-4 py-8">
      <h1 className="text-5xl">My claims</h1>
      {claims.items.length > 0 ? (
        claims.items.map((claim) => <ClaimTicket key={claim.offerId} claim={claim} />)
      ) : (
        <div className="flex flex-col items-start gap-4">
          <p>You have no claims yet. When you claim an offer, its QR code will be here.</p>
          <Link href="/" className="btn bg-lotus text-white">
            Find an offer
          </Link>
        </div>
      )}
      <Pager page={page} more={claims.more} link={(next) => pathWith("/claims", { page: next })} />
    </div>
  );
}
