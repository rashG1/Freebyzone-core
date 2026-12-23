"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { useSession } from "@/components/session-provider";
import { readMessage } from "@/lib/api-client";

type ClaimButtonProps = { offerId: string; action: string };

export function ClaimButton({ offerId, action }: ClaimButtonProps) {
  const { signedIn, apiFetch } = useSession();
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");

  async function claim() {
    setBusy(true);
    setMessage("");
    try {
      const response = await apiFetch("claims", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ offerId }),
      });
      if (response.ok) router.push("/claims");
      else if (response.status !== 401) setMessage(await readMessage(response));
    } catch {
      setMessage("You seem to be offline. Check your connection and try again.");
    }
    setBusy(false);
  }

  if (!signedIn && !busy) {
    return (
      <Link href={`/login?${new URLSearchParams({ next: `/offers/${offerId}` })}`} className="btn w-full bg-lotus text-lg text-white">
        Log in to {action}
      </Link>
    );
  }

  return (
    <div className="flex flex-col gap-3">
      <button type="button" onClick={claim} disabled={busy} className="btn w-full bg-lotus text-lg text-white">
        {action.charAt(0).toUpperCase() + action.slice(1)}
      </button>
      <div role="status">{message && <p className="rounded-md bg-tint p-3 font-semibold text-lotus-dark">{message}</p>}</div>
    </div>
  );
}
