"use client";

import { SiteFrame } from "@/components/site-frame";

export default function ErrorPage() {
  return (
    <SiteFrame>
      <div className="mx-auto w-full flex max-w-3xl flex-col items-start gap-4 px-4 py-12">
        <h1 className="text-5xl">This page can&apos;t open right now</h1>
        <p>This is a problem on our side. Please try again in a moment.</p>
        <button type="button" onClick={() => window.location.reload()} className="btn bg-lotus text-white">
          Try again
        </button>
      </div>
    </SiteFrame>
  );
}
