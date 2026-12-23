import { expect, test } from "vitest";
import { countdown, dayLabel, localDateTime, localDayAt, toInstant, whenLabel } from "@/lib/dates";
import { copyOf, detailsOf, draftOf, offerSchema } from "@/lib/offer-form";
import { linkFrom, roomSchema, shopSchema } from "@/lib/shop-form";
import type { MyOffer, Offer } from "@/lib/api/types";

const NOW = "2026-12-24T09:00";
const offer = {
  kind: "INSTANT",
  category: "FOOD",
  title: "Free cake",
  about: "One slice of any cake.",
  conditions: "One for each person.",
  stock: "20",
  opens: "2026-12-30T14:00",
  closes: "2026-12-30T17:00",
  results: "",
  useUntil: "2026-12-31T21:00",
  imageId: "",
  pin: "",
};
const draw = { kind: "DRAW", results: "2026-12-30T19:00" };
const read = (change: object = {}) => offerSchema(NOW).safeParse({ ...offer, ...change });
const badFields = (change: object) => read(change).error?.issues.map((issue) => issue.path[0]) ?? [];

test("sends an offer in the form the service expects", () => {
  expect(read({ keepOrder: "yes", pin: "2" }).data).toEqual({
    kind: "INSTANT",
    keepOrder: true,
    category: "FOOD",
    title: "Free cake",
    about: "One slice of any cake.",
    conditions: "One for each person.",
    stock: 20,
    opensAt: "2026-12-30T08:30:00.000Z",
    closesAt: "2026-12-30T11:30:00.000Z",
    resultsAt: null,
    useUntil: "2026-12-31T15:30:00.000Z",
    imageId: null,
    pin: 2,
  });
});

test("opens now when no opening time is chosen", () => {
  expect(read({ opens: "" }).data?.opensAt).toBe(toInstant(NOW));
});

test("leaves out what does not fit the kind of offer", () => {
  expect(read({ kind: "OPEN", stock: "20", keepOrder: "yes" }).data).toMatchObject({ stock: null, keepOrder: false, resultsAt: null });
  expect(read(draw).data?.resultsAt).toBe("2026-12-30T13:30:00.000Z");
});

test.each<[object, string]>([
  [{ title: "   " }, "title"],
  [{ about: "" }, "about"],
  [{ conditions: "" }, "conditions"],
  [{ stock: "0" }, "stock"],
  [{ stock: "2.5" }, "stock"],
  [{ stock: "many" }, "stock"],
  [{ stock: "" }, "stock"],
  [{ closes: "2026-12-30T13:00" }, "closes"],
  [{ closes: "" }, "closes"],
  [{ useUntil: "2026-12-30T16:00" }, "useUntil"],
  [{ kind: "DRAW" }, "results"],
  [{ ...draw, results: "2026-12-30T16:00" }, "results"],
  [{ ...draw, useUntil: "2026-12-30T18:00" }, "useUntil"],
])("refuses the offer %j", (change, field) => {
  expect(badFields(change)).toContain(field);
});

const mine = {
  offer: { ...read(draw).data!, id: "1", state: "UPCOMING", imageId: "picture" } as unknown as Offer,
  roomId: "room",
  pin: 1,
  keepOrder: false,
  claimed: 0,
  used: 0,
} satisfies MyOffer;

test("an unchanged offer is sent back as it was", () => {
  const { roomId, ...draft } = draftOf(mine);
  expect(roomId).toBe("room");
  expect(offerSchema(NOW).parse(draft)).toEqual(detailsOf(mine));
});

test("publishing again keeps the text and chooses new times", () => {
  const copy = copyOf(mine, Date.parse("2027-01-10T04:30:00Z"));
  expect(copy).toMatchObject({ title: "Free cake", imageId: "picture", pin: "", opens: "", closes: "2027-01-10T13:00" });
});

test("shows dates in Sri Lanka time", () => {
  const lateEvening = Date.UTC(2026, 11, 23, 20, 0);
  expect(dayLabel(0, lateEvening)).toBe("Thursday, 24 December");
  expect(localDateTime(lateEvening)).toBe("2026-12-24T01:30");
  expect(localDayAt(1, "14:00", lateEvening)).toBe("2026-12-25T14:00");
  expect(toInstant("2026-12-24T01:30")).toBe(new Date(lateEvening).toISOString());
});

test("says today and tomorrow", () => {
  const now = Date.UTC(2026, 11, 24, 4, 0);
  expect(whenLabel("2026-12-24T11:30:00Z", now)).toBe("today, 5 PM");
  expect(whenLabel("2026-12-25T03:15:00Z", now)).toBe("tomorrow, 8:45 AM");
  expect(whenLabel("2026-12-29T04:30:00Z", now)).toBe("Tuesday, 29 December, 10 AM");
});

test.each([
  [0, "00:00"],
  [59_001, "01:00"],
  [3_725_000, "1:02:05"],
])("counts down from %i ms", (ms, label) => {
  expect(countdown(ms)).toBe(label);
});

test("reads shop details", () => {
  const shop = { name: "Lake Road Café", about: "Coffee by the lake.", place: "Kandy", phone: "077 555 0123" };
  expect(shopSchema.parse(shop).phone).toBe("+94775550123");
  expect(shopSchema.safeParse({ ...shop, phone: "12" }).success).toBe(false);
});

test.each([
  ["Lake Road Café", "lake-road-cafe"],
  ["  Nova & Sons!  ", "nova-sons"],
])("suggests a link for %s", (name, link) => {
  expect(linkFrom(name)).toBe(link);
  expect(roomSchema.safeParse({ name, about: "Our own page.", link, color: "LEAF" }).success).toBe(true);
});

test.each(["ab", "-lake", "lake road", "lake_road"])("refuses the link %s", (link) => {
  expect(roomSchema.shape.link.safeParse(link).success).toBe(false);
});
