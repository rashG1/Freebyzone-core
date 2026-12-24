import { z } from "zod";
import { categories, offerKinds, type MyOffer } from "@/lib/api/types";
import { localDateTime, localDayAt, toInstant } from "@/lib/dates";

const HOUR_MS = 60 * 60 * 1000;

const dateTime = z.string().regex(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/, "Choose a date and time.");
const words = (min: number, max: number) =>
  z.string().trim().min(min, `Write at least ${min} letters.`).max(max, `Use at most ${max} letters.`);
const optional = <T extends z.ZodType>(type: T) => z.preprocess((value) => value || null, type.nullable());

export function offerSchema(now: string) {
  return z
    .object({
      kind: z.enum(offerKinds),
      keepOrder: z.coerce.boolean().default(false),
      category: z.enum(categories),
      title: words(3, 60),
      about: words(3, 160),
      conditions: words(3, 300),
      stock: optional(z.coerce.number("Enter a number.").int("Use a whole number.").min(1, "Use 1 or more.")),
      opens: optional(dateTime),
      closes: dateTime,
      results: optional(dateTime),
      useUntil: dateTime,
      imageId: optional(z.string()),
      pin: optional(z.coerce.number().int()),
    })
    .transform((offer) => ({
      ...offer,
      opens: offer.opens ?? now,
      keepOrder: offer.kind === "INSTANT" && offer.keepOrder,
      stock: offer.kind === "OPEN" ? null : offer.stock,
      results: offer.kind === "DRAW" ? offer.results : null,
    }))
    .superRefine((offer, context) => {
      const check = (right: boolean, path: string, message: string) => {
        if (!right) context.addIssue({ code: "custom", path: [path], message });
      };
      check(offer.kind === "OPEN" || offer.stock !== null, "stock", "Enter a number.");
      check(offer.closes > offer.opens, "closes", "Close after it opens.");
      check(offer.closes > now, "closes", "Choose a time from now on.");
      if (offer.kind === "DRAW") check(offer.results !== null && offer.results > offer.closes, "results", "Give the results after it closes.");
      check(offer.useUntil >= (offer.results ?? offer.closes), "useUntil", offer.results ? "Choose a day after the results." : "Choose a time after it closes.");
    })
    .transform(({ opens, closes, results, useUntil, ...offer }) => ({
      ...offer,
      opensAt: toInstant(opens),
      closesAt: toInstant(closes),
      resultsAt: results && toInstant(results),
      useUntil: toInstant(useUntil),
    }));
}

export type OfferDetails = z.output<ReturnType<typeof offerSchema>>;

export function detailsOf({ offer, keepOrder, pin }: MyOffer): OfferDetails {
  const { kind, category, title, about, conditions, stock, opensAt, closesAt, resultsAt, useUntil, imageId } = offer;
  return { kind, keepOrder, category, title, about, conditions, stock, opensAt, closesAt, resultsAt, useUntil, imageId, pin };
}

export type OfferDraft = Pick<OfferDetails, "kind" | "keepOrder" | "category" | "title" | "about" | "conditions"> &
  Record<"roomId" | "stock" | "opens" | "closes" | "results" | "useUntil" | "imageId" | "pin", string>;

function newTimes(now: number) {
  return {
    opens: "",
    closes: localDateTime(now + 3 * HOUR_MS),
    results: localDateTime(now + 4 * HOUR_MS),
    useUntil: localDayAt(7, "21:00", now),
  };
}

export function emptyDraft(now = Date.now()): OfferDraft {
  return {
    kind: "INSTANT",
    keepOrder: false,
    category: "FOOD",
    title: "",
    about: "",
    conditions: "One for each person. No purchase needed.",
    stock: "20",
    roomId: "",
    imageId: "",
    pin: "",
    ...newTimes(now),
  };
}

export function draftOf(mine: MyOffer): OfferDraft {
  const { opensAt, closesAt, resultsAt, useUntil, ...details } = detailsOf(mine);
  return {
    ...details,
    stock: String(details.stock ?? ""),
    imageId: details.imageId ?? "",
    pin: String(details.pin ?? ""),
    roomId: mine.roomId ?? "",
    opens: localDateTime(opensAt),
    closes: localDateTime(closesAt),
    results: resultsAt ? localDateTime(resultsAt) : "",
    useUntil: localDateTime(useUntil),
  };
}

export function copyOf(mine: MyOffer, now = Date.now()): OfferDraft {
  return { ...draftOf(mine), pin: "", ...newTimes(now) };
}
