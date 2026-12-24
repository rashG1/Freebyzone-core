import { expect, test } from "vitest";
import type { Claim, Offer, ScannedClaim } from "@/lib/api/types";
import { availability, claimText, cleanCode, conditionList, refusal, showCode, timing } from "@/lib/offer-text";

const NOW = Date.UTC(2026, 11, 24, 4, 0);
const offer: Pick<Offer, "kind" | "state" | "stock" | "remaining" | "entries" | "opensAt" | "closesAt" | "resultsAt" | "drawnAt"> = {
  kind: "INSTANT",
  state: "LIVE",
  stock: 20,
  remaining: 7,
  entries: null,
  opensAt: "2026-12-24T03:00:00Z",
  closesAt: "2026-12-24T11:30:00Z",
  resultsAt: null,
  drawnAt: null,
};

test.each<[object, string]>([
  [{}, "7 of 20 left"],
  [{ state: "SOLD_OUT", remaining: 0 }, "Sold out"],
  [{ state: "UPCOMING" }, "20 available"],
  [{ kind: "OPEN", stock: null }, "Open to everyone"],
  [{ kind: "DRAW", stock: 1, entries: 1284 }, "1 prize, 1,284 people entered"],
  [{ kind: "DRAW", stock: 10, entries: 1 }, "10 prizes, 1 person entered"],
])("tells how many are left for %j", (change, text) => {
  expect(availability({ ...offer, ...change })).toBe(text);
});

test.each<[object, string]>([
  [{}, "Open until today, 5 PM"],
  [{ state: "UPCOMING", opensAt: "2026-12-25T03:30:00Z" }, "Opens tomorrow, 9 AM"],
  [{ state: "CLOSED" }, "Closed"],
  [{ state: "CLOSED", resultsAt: "2026-12-24T13:30:00Z" }, "Closed, results today, 7 PM"],
  [{ state: "CLOSED", drawnAt: "2026-12-24T03:59:00Z" }, "The results are out"],
])("tells the time for %j", (change, text) => {
  expect(timing({ ...offer, ...change }, NOW)).toBe(text);
});

test("splits conditions into a list", () => {
  expect(conditionList("One for each person. No purchase needed.\nUse it before 9.30 PM")).toEqual([
    "One for each person.",
    "No purchase needed.",
    "Use it before 9.30 PM",
  ]);
});

test("cleans and shows claim codes", () => {
  expect(cleanCode(" k7m4-qx2p ")).toBe("K7M4QX2P");
  expect(showCode("K7M4QX2P")).toBe("K7M4 QX2P");
});

test("tells winners and people on the standby list what to do", () => {
  const claim = { confirmBy: "2026-12-25T13:30:00Z", useUntil: "2026-12-30T13:30:00Z", standbyNumber: 5 } as Claim;
  expect(claimText({ ...claim, status: "WON" }, NOW).text).toContain("Confirm before tomorrow, 7 PM");
  expect(claimText({ ...claim, status: "STANDBY" }, NOW).title).toBe("You're number 5 on the standby list");
});

test.each<[object, string | undefined]>([
  [{ status: "RESERVED" }, undefined],
  [{ status: "REDEEMED", redeemedAt: "2026-12-24T03:30:00Z" }, "This code was already used today, 9 AM."],
  [{ status: "EXPIRED" }, "The time to use this offer ended today, 8 AM."],
  [{ status: "CANCELLED" }, "This claim was cancelled."],
])("tells the shop when a code can't be used: %j", (change, text) => {
  expect(refusal({ useUntil: "2026-12-24T02:30:00Z", redeemedAt: null, ...change } as ScannedClaim, NOW)).toBe(text);
});
