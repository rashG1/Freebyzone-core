import type { Claim, Offer, ScannedClaim } from "@/lib/api/types";
import { whenLabel } from "@/lib/dates";

type OfferTimes = Pick<Offer, "kind" | "state" | "opensAt" | "closesAt" | "resultsAt" | "drawnAt">;
type OfferAmounts = Pick<Offer, "kind" | "state" | "stock" | "remaining" | "entries">;

export const amount = (value: number | null) => (value ?? 0).toLocaleString("en-US");

const people = (value: number | null) => (value === 1 ? "1 person" : `${amount(value)} people`);

export function availability(offer: OfferAmounts) {
  if (offer.kind === "OPEN") return "Open to everyone";
  if (offer.kind === "DRAW") {
    const prizes = offer.stock === 1 ? "1 prize" : `${amount(offer.stock)} prizes`;
    return offer.state === "UPCOMING" ? prizes : `${prizes}, ${people(offer.entries)} entered`;
  }
  if (offer.state === "SOLD_OUT") return "Sold out";
  if (offer.state === "UPCOMING") return `${amount(offer.stock)} available`;
  return `${amount(offer.remaining)} of ${amount(offer.stock)} left`;
}

export function timing(offer: OfferTimes, now = Date.now()) {
  if (offer.state === "UPCOMING") return `Opens ${whenLabel(offer.opensAt, now)}`;
  if (offer.drawnAt) return "The results are out";
  if (offer.state === "CLOSED" && offer.resultsAt) return `Closed, results ${whenLabel(offer.resultsAt, now)}`;
  if (offer.state === "CLOSED") return "Closed";
  return `Open until ${whenLabel(offer.closesAt, now)}`;
}

export function conditionList(conditions: string) {
  return conditions
    .split(/\n|(?<=[.!?])\s+/)
    .map((line) => line.trim())
    .filter(Boolean);
}

export function claimText(claim: Claim, now = Date.now()): { title: string; text: string } {
  switch (claim.status) {
    case "RESERVED":
      return { title: "Ready to use", text: `Show this QR code in the shop. Use it before ${whenLabel(claim.useUntil, now)}.` };
    case "REDEEMED":
      return { title: "Used", text: `You used this ${whenLabel(claim.redeemedAt ?? claim.useUntil, now)}.` };
    case "ENTERED":
      return { title: "You're in!", text: `Results ${whenLabel(claim.resultsAt ?? claim.useUntil, now)}.` };
    case "WON":
      return { title: "You won!", text: `Confirm before ${whenLabel(claim.confirmBy ?? claim.useUntil, now)}, or the prize goes to the next person.` };
    case "STANDBY":
      return { title: `You're number ${claim.standbyNumber} on the standby list`, text: "If a winner doesn't confirm, the prize can be yours." };
    case "NOT_SELECTED":
      return { title: "Not this time", text: "Winners are picked at random. There are more offers to claim." };
    case "EXPIRED":
      return { title: "Time is up", text: "The time to use this has ended." };
    case "CANCELLED":
      return { title: "Cancelled", text: "The shop removed this offer, or your account changed." };
  }
}

export function refusal({ status, redeemedAt, useUntil }: ScannedClaim, now = Date.now()) {
  if (status === "RESERVED") return undefined;
  if (status === "REDEEMED") return `This code was already used ${whenLabel(redeemedAt ?? useUntil, now)}.`;
  if (status === "EXPIRED") return `The time to use this offer ended ${whenLabel(useUntil, now)}.`;
  return "This claim was cancelled.";
}

export const cleanCode = (value: string) => value.toUpperCase().replace(/[^A-Z0-9]/g, "").slice(0, 64);

export const showCode = (code: string) => code.replace(/(.{4})(?=.)/g, "$1 ");
