export type OfferKind = "instant" | "draw" | "open";
export type OfferArt = "coffee" | "kottu" | "phones" | "haircut";

export type Offer = {
  id: string;
  kind: OfferKind;
  art: OfferArt;
  shopId: string;
  title: string;
  summary: string;
  when: string;
  availability: string;
  conditions: string[];
};

export type Shop = { id: string; name: string; about: string; place: string };

const shops: Shop[] = [
  { id: "lake-road-cafe", name: "Lake Road Café", about: "Coffee and short eats by the lake. Open 7 AM to 9 PM every day.", place: "Kandy, 400 m from you" },
  { id: "hela-kottu-house", name: "Hela Kottu House", about: "Kottu made fresh every evening. Open 5 PM to 11 PM.", place: "Kandy, 900 m from you" },
  { id: "nova-mobile", name: "Nova Mobile", about: "Phones, repairs and accessories.", place: "Kandy, 1.2 km from you" },
  { id: "salon-araliya", name: "Salon Araliya", about: "Haircuts and styling for everyone.", place: "Kandy, 700 m from you" },
];

const offers: Offer[] = [
  {
    id: "free-coffee",
    kind: "instant",
    art: "coffee",
    shopId: "lake-road-cafe",
    title: "Free coffee, 2 to 5 PM",
    summary: "Any hot coffee, one cup for each person.",
    when: "Quiet hours, today only",
    availability: "7 of 20 left",
    conditions: ["One cup for each verified phone number.", "Use it today, 2 to 5 PM.", "You don't have to buy anything."],
  },
  {
    id: "kottu-discount",
    kind: "open",
    art: "kottu",
    shopId: "hela-kottu-house",
    title: "20% off any kottu",
    summary: "Show this page when you pay. No claim needed.",
    when: "Until Sunday, 27 December",
    availability: "Open to everyone",
    conditions: ["For kottu eaten in or taken away.", "Can't be used with other discounts."],
  },
  {
    id: "win-a-phone",
    kind: "draw",
    art: "phones",
    shopId: "nova-mobile",
    title: "Win one of 10 phones",
    summary: "Entering is free. Early or late makes no difference.",
    when: "Results on Friday, 7 PM",
    availability: "1,284 people entered",
    conditions: ["One entry for each verified phone number.", "Winners are picked at random.", "Winners confirm within 24 hours."],
  },
  {
    id: "free-haircut",
    kind: "instant",
    art: "haircut",
    shopId: "salon-araliya",
    title: "Free haircut, first visit",
    summary: "For people who are new to the salon.",
    when: "Tuesday, 29 December, 10 AM to 1 PM",
    availability: "3 of 12 left",
    conditions: ["For your first visit only.", "Come between 10 AM and 1 PM."],
  },
];

export async function getOffers(filter: { kind?: string; search?: string; shopId?: string } = {}) {
  const words = filter.search?.trim().toLowerCase() ?? "";
  return offers
    .map((offer) => ({ ...offer, shop: shops.find((shop) => shop.id === offer.shopId)! }))
    .filter((offer) => !filter.kind || offer.kind === filter.kind)
    .filter((offer) => !filter.shopId || offer.shopId === filter.shopId)
    .filter((offer) => `${offer.title} ${offer.shop.name}`.toLowerCase().includes(words));
}

export async function getOffer(id: string) {
  return (await getOffers()).find((offer) => offer.id === id);
}

export async function getShop(id: string) {
  return shops.find((shop) => shop.id === id);
}
