import "server-only";
import { redirect } from "next/navigation";
import { cache } from "react";
import { z } from "zod";
import { readMine } from "@/lib/api/read";
import { claimAnswerType, claimType, listOf, myOfferType, placeType, roomType, shopType, visitsType } from "@/lib/api/types";
import { requireSession } from "@/lib/session/server";

const EMPTY = { items: [], more: false };

export const getMyShop = cache(() => readMine("shops/mine", shopType));

export async function requireShop(currentPath: string) {
  await requireSession(currentPath);
  const shop = await getMyShop();
  if (shop?.status !== "APPROVED") redirect("/shop/details");
  return shop;
}

export async function getMyOffers(page = 0) {
  return (await readMine(`offers/mine?page=${page}`, listOf(myOfferType))) ?? EMPTY;
}

export const getMyOffer = (id: string) => readMine(`offers/mine/${encodeURIComponent(id)}`, myOfferType);

export async function getPlaces() {
  return (await readMine("offers/places", z.array(placeType))) ?? [];
}

export async function getMyRooms() {
  return (await readMine("rooms/mine", z.array(roomType))) ?? [];
}

export async function getVisits() {
  return (await readMine("redemptions/visits", visitsType)) ?? [];
}

export async function getMyClaims(page = 0) {
  return (await readMine(`claims?page=${page}`, listOf(claimType))) ?? EMPTY;
}

export const getClaimAnswer = (offerId: string) => readMine(`claims/${encodeURIComponent(offerId)}`, claimAnswerType);
