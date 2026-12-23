import Link from "next/link";
import { SiteFrame } from "@/components/site-frame";

export default function NotFound() {
  return (
    <SiteFrame>
      <div className="mx-auto w-full flex max-w-3xl flex-col items-start gap-4 px-4 py-12">
        <h1 className="text-5xl">We can&apos;t find this page</h1>
        <p>The offer may have ended, or the link may be wrong.</p>
        <Link href="/" className="btn bg-lotus text-white">
          See open offers
        </Link>
      </div>
    </SiteFrame>
  );
}
