import type { Category, Offer, OfferKind, RoomColor } from "@/lib/api/types";

export const kindNames: Record<OfferKind, { name: string; text: string }> = {
  INSTANT: { name: "Claim now", text: "Limited items. First to claim gets it." },
  DRAW: { name: "Draw", text: "Few prizes, many people. Winners are random." },
  OPEN: { name: "Open to everyone", text: "No item limit, such as 20% off." },
};

export const categoryNames: Record<Category, string> = {
  FOOD: "Food",
  DRINKS: "Drinks",
  BEAUTY: "Hair and beauty",
  PHONES: "Phones",
  FASHION: "Clothes",
  OTHER: "Something else",
};

export const roomLooks: Record<RoomColor, { name: string; band: string }> = {
  LOTUS: { name: "Lotus", band: "bg-lotus" },
  ROYAL: { name: "Royal blue", band: "bg-royal" },
  LEAF: { name: "Leaf green", band: "bg-leaf" },
  SUNSET: { name: "Sunset", band: "bg-sunset" },
  OCEAN: { name: "Ocean", band: "bg-ocean" },
};

export const stateNames: Record<Offer["state"], string> = {
  UPCOMING: "Scheduled",
  LIVE: "Live",
  SOLD_OUT: "Sold out",
  CLOSED: "Ended",
};
