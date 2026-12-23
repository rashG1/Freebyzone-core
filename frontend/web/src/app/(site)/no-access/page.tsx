import type { Metadata } from "next";
import Link from "next/link";

export const metadata: Metadata = { title: "No access" };

export default function NoAccessPage() {
  return (
    <div className="mx-auto flex w-full max-w-3xl flex-col items-start gap-4 px-4 py-12">
      <h1 className="text-5xl">You can&apos;t open this page</h1>
      <p>This page is for a different kind of account. If you were just given access, log out and log in again.</p>
      <Link href="/" className="btn bg-lotus text-white">
        See open offers
      </Link>
    </div>
  );
}
