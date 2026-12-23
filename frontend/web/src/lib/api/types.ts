import { z } from "zod";

const time = z.string();
const text = z.string();

export const offerKinds = ["INSTANT", "DRAW", "OPEN"] as const;
export const categories = ["FOOD", "DRINKS", "BEAUTY", "PHONES", "FASHION", "OTHER"] as const;
export const roomColors = ["LOTUS", "ROYAL", "LEAF", "SUNSET", "OCEAN"] as const;
export const shopStatuses = ["PENDING", "APPROVED", "REFUSED", "SUSPENDED"] as const;
export const roomStatuses = ["PENDING", "ACTIVE", "REFUSED", "SUSPENDED"] as const;

export const listOf = <T extends z.ZodType>(item: T) => z.object({ items: z.array(item), more: z.boolean() });

export const offerType = z.object({
  id: text,
  kind: z.enum(offerKinds),
  state: z.enum(["UPCOMING", "LIVE", "SOLD_OUT", "CLOSED"]),
  category: z.enum(categories),
  title: text,
  about: text,
  conditions: text,
  stock: z.number().nullable(),
  remaining: z.number().nullable(),
  opensAt: time,
  closesAt: time,
  resultsAt: time.nullable(),
  useUntil: time,
  imageId: text.nullable(),
  pinned: z.boolean(),
  shopId: text,
  shopName: text,
  shopPlace: text,
  roomLink: text.nullable(),
  roomName: text.nullable(),
  entries: z.number().nullable(),
  entryPrint: text.nullable(),
  drawSeed: text.nullable(),
  drawnAt: time.nullable(),
});

export const myOfferType = z.object({
  offer: offerType,
  roomId: text.nullable(),
  pin: z.number().nullable(),
  keepOrder: z.boolean(),
  claimed: z.number(),
  used: z.number(),
});

export const planType = z.object({
  name: text,
  ownRoom: z.boolean(),
  roomDays: z.number(),
  liveOffers: z.number(),
  itemsPerOffer: z.number(),
  daysPerOffer: z.number(),
  roomImages: z.number(),
  pinnedOffers: z.number(),
  featured: z.boolean(),
});

export const placeType = z.object({
  roomId: text.nullable(),
  name: text,
  plan: planType,
  images: z.array(text),
  liveOffers: z.number(),
});

export const publicShopType = z.object({ id: text, name: text, about: text, place: text, phone: text });

export const shopType = publicShopType.extend({
  ownerId: text,
  status: z.enum(shopStatuses),
  reviewNote: text.nullable(),
  createdAt: time,
});

export const roomCardType = z.object({
  link: text,
  name: text,
  about: text,
  color: z.enum(roomColors),
  bannerId: text.nullable(),
  shopName: text,
  place: text,
  featured: z.boolean(),
});

export const roomPageType = z.object({
  id: text,
  link: text,
  name: text,
  about: text,
  color: z.enum(roomColors),
  bannerId: text.nullable(),
  images: z.array(text),
  featured: z.boolean(),
  shop: publicShopType,
});

export const roomType = z.object({
  id: text,
  link: text,
  name: text,
  about: text,
  color: z.enum(roomColors),
  bannerId: text.nullable(),
  images: z.array(text),
  imageLimit: z.number(),
  plan: text.nullable(),
  requestedPlan: text.nullable(),
  planEndsAt: time.nullable(),
  open: z.boolean(),
  status: z.enum(roomStatuses),
  reviewNote: text.nullable(),
  createdAt: time,
  shopId: text,
  shopName: text,
});

export const claimType = z.object({
  offerId: text,
  kind: z.enum(offerKinds),
  category: z.enum(categories),
  title: text,
  conditions: text,
  imageId: text.nullable(),
  shopId: text,
  shopName: text,
  shopPlace: text,
  status: z.enum(["RESERVED", "REDEEMED", "ENTERED", "WON", "STANDBY", "NOT_SELECTED", "EXPIRED", "CANCELLED"]),
  code: text.nullable(),
  standbyNumber: z.number().nullable(),
  claimedAt: time,
  useUntil: time,
  resultsAt: time.nullable(),
  confirmBy: time.nullable(),
  redeemedAt: time.nullable(),
});

export const claimAnswerType = z.object({
  state: z.enum(["SAVED", "PENDING", "REFUSED", "NONE"]),
  reason: text.nullable(),
  message: text.nullable(),
  claim: claimType.nullable(),
});

export const scannedClaimType = z.object({
  offerId: text,
  title: text,
  conditions: text,
  status: claimType.shape.status,
  claimedAt: time,
  useUntil: time,
  redeemedAt: time.nullable(),
});

export const visitsType = z.array(z.object({ day: text, visits: z.number() }));

export const summaryType = z.object({
  waitingShops: z.number(),
  waitingRooms: z.number(),
  approvedShops: z.number(),
  openRooms: z.number(),
  liveOffers: z.number(),
  claims: z.number(),
  visits: z.number(),
});

export const adminUserType = z.object({
  id: text,
  name: text,
  phone: text,
  roles: z.array(text),
  status: z.enum(["ACTIVE", "SUSPENDED"]),
  joinedAt: time,
});

export type Offer = z.infer<typeof offerType>;
export type OfferKind = Offer["kind"];
export type Category = Offer["category"];
export type MyOffer = z.infer<typeof myOfferType>;
export type Plan = z.infer<typeof planType>;
export type Place = z.infer<typeof placeType>;
export type PublicShop = z.infer<typeof publicShopType>;
export type Shop = z.infer<typeof shopType>;
export type RoomCard = z.infer<typeof roomCardType>;
export type RoomPage = z.infer<typeof roomPageType>;
export type Room = z.infer<typeof roomType>;
export type RoomColor = Room["color"];
export type Claim = z.infer<typeof claimType>;
export type ClaimAnswer = z.infer<typeof claimAnswerType>;
export type ScannedClaim = z.infer<typeof scannedClaimType>;
export type AdminUser = z.infer<typeof adminUserType>;
