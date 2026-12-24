"use client";

import Link from "next/link";
import { useEffect, useState, type ReactNode } from "react";
import { FormMessage } from "@/components/form-message";
import { useSession } from "@/components/session-provider";
import { useAction } from "@/components/use-action";
import { useServerTime } from "@/components/use-server-time";
import { claimAnswerType, type ClaimAnswer, type Offer } from "@/lib/api/types";
import { countdown, whenLabel } from "@/lib/dates";
import { claimText } from "@/lib/offer-text";

const FIRST_CHECK_MS = 1000;
const SLOWEST_CHECK_MS = 8000;
const COUNTDOWN_FROM_MS = 24 * 60 * 60 * 1000;
const BUSY_TRIES = 4;

type ClaimPanelProps = { offer: Offer; serverNow: number; firstAnswer: ClaimAnswer | null };

export function ClaimPanel({ offer, serverNow, firstAnswer }: ClaimPanelProps) {
  const { signedIn, apiFetch } = useSession();
  const { busy, problem, send } = useAction();
  const [answer, setAnswer] = useState(firstAnswer);
  const now = useServerTime(serverNow);
  const waiting = answer?.state === "PENDING";

  useEffect(() => {
    if (!waiting) return;
    let wait = FIRST_CHECK_MS;
    let timer = setTimeout(check, wait);

    async function check() {
      const response = await apiFetch(`claims/${offer.id}`).catch(() => null);
      const next = response?.ok ? claimAnswerType.parse(await response.json()) : null;
      if (next && next.state !== "PENDING") return setAnswer(next);
      wait = Math.min(wait * 1.5, SLOWEST_CHECK_MS);
      timer = setTimeout(check, wait + Math.random() * FIRST_CHECK_MS);
    }

    return () => clearTimeout(timer);
  }, [waiting, apiFetch, offer.id]);

  async function claim() {
    const result = await send("POST", "claims", { offerId: offer.id }, BUSY_TRIES);
    if (result) setAnswer(claimAnswerType.parse(result));
  }

  if (answer?.claim) {
    const { title, text } = claimText(answer.claim, now);
    return (
      <Box look="bg-ticket" title={title} text={text}>
        <Link href="/claims" className="btn bg-ink text-lg text-white">
          {answer.claim.status === "RESERVED" ? "Open my QR code" : "Open my claims"}
        </Link>
      </Box>
    );
  }

  if (waiting) {
    return (
      <Box look="bg-info-tint" title="Request received" text="You're in the queue. Your answer will show here, so keep this page open.">
        <progress aria-label="Waiting for your answer" className="h-2 w-full accent-info" />
      </Box>
    );
  }

  if (offer.kind === "OPEN") {
    return <Box look="bg-ticket" title="No claim needed" text="Show this page in the shop when you pay." />;
  }

  if (now < Date.parse(offer.opensAt)) {
    const left = Date.parse(offer.opensAt) - now;
    return (
      <Box look="bg-ticket" title={left < COUNTDOWN_FROM_MS ? `Opens in ${countdown(left)}` : "Opens soon"} text={`It opens ${whenLabel(offer.opensAt, now)}. The button will show here.`}>
        {!signedIn && <LoginLink offerId={offer.id}>Log in now to be ready</LoginLink>}
      </Box>
    );
  }

  if (answer?.state === "REFUSED") return <Box look="bg-tint" title="Not this time" text={answer.message ?? "This offer can't be claimed now."} />;
  if (now >= Date.parse(offer.closesAt)) return <Box look="bg-tint" title="This offer has closed" text="You can claim another one below." />;
  if (offer.state === "SOLD_OUT") return <Box look="bg-tint" title="Sold out" text="All items are taken. You can claim another one below." />;

  const action = offer.kind === "DRAW" ? "Enter the draw" : "Claim this offer";
  if (!signedIn && !busy) return <LoginLink offerId={offer.id}>Log in to {offer.kind === "DRAW" ? "enter the draw" : "claim this offer"}</LoginLink>;

  return (
    <div className="flex flex-col gap-3">
      <button type="button" onClick={claim} disabled={busy} className="btn w-full bg-lotus text-lg text-white">
        {busy ? "Sending" : action}
      </button>
      <FormMessage text={problem} />
    </div>
  );
}

type BoxProps = { look: string; title: string; text: string; children?: ReactNode };

function Box({ look, title, text, children }: BoxProps) {
  return (
    <div role="status" className={`flex flex-col gap-3 rounded-xl p-5 ${look}`}>
      <p className="font-display text-4xl font-bold leading-none tabular-nums">{title}</p>
      <p>{text}</p>
      {children}
    </div>
  );
}

function LoginLink({ offerId, children }: { offerId: string; children: ReactNode }) {
  return (
    <Link href={`/login?${new URLSearchParams({ next: `/offers/${offerId}` })}`} className="btn w-full bg-lotus text-lg text-white">
      {children}
    </Link>
  );
}
