import "server-only";
import { cache } from "react";
import { z } from "zod";
import { readPublic } from "@/lib/api/read";
import { listOf, offerType, planType, publicShopType, roomCardType, roomPageType, type Offer, type OfferKind } from "@/lib/api/types";

const EMPTY = { items: [], more: false };
const isId = (value: string) => z.uuid().safeParse(value).success;
const isLink = (value: string) => /^[a-z0-9-]{3,40}$/.test(value);

type OfferFilter = { kind?: OfferKind; search?: string; shopId?: string; roomId?: string; page?: number };

export async function getOffers(filter: OfferFilter = {}) {
  const query = new URLSearchParams();
  for (const [name, value] of Object.entries(filter)) if (value) query.set(name, String(value));
  return (await readPublic(`offers?${query}`, listOf(offerType))) ?? EMPTY;
}

export async function getSimilarOffers(offer: Offer) {
  const { items } = await getOffers();
  const sameCategory = (other: Offer) => Number(other.category === offer.category);
  return items
    .filter((other) => other.id !== offer.id && other.state === "LIVE")
    .sort((one, two) => sameCategory(two) - sameCategory(one))
    .slice(0, 3);
}

export const getOffer = cache(async (id: string) => (isId(id) ? readPublic(`offers/${id}`, offerType) : null));

export const getShop = cache(async (id: string) => (isId(id) ? readPublic(`shops/${id}`, publicShopType) : null));

export const getRoom = cache(async (link: string) => (isLink(link) ? readPublic(`rooms/${link}`, roomPageType) : null));

export async function getRooms(page = 0) {
  return (await readPublic(`rooms?page=${page}`, listOf(roomCardType))) ?? EMPTY;
}

export const getPlans = cache(async () => (await readPublic("plans", z.record(z.string(), planType))) ?? {});
