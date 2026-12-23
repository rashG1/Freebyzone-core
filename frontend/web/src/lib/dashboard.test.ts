import { expect, test } from "vitest";
import { dayLabel, localDateTime, localDayAt } from "@/lib/dates";
import { offerSchema } from "@/lib/offer-form";
import { checkClaim } from "@/lib/sample/claims";

const offer = {
  kind: "instant",
  title: "Free cake",
  stock: "20",
  opens: "2026-12-30T14:00",
  closes: "2026-12-30T17:00",
  conditions: "One for each person.",
  weekly: false,
};
const badFields = (change: object) => {
  const parsed = offerSchema("2026-12-24T09:00").safeParse({ ...offer, ...change });
  return parsed.success ? [] : parsed.error.issues.map((issue) => issue.path[0]);
};

test("accepts a complete offer", () => {
  expect(badFields({})).toEqual([]);
  expect(badFields({ kind: "open", stock: undefined })).toEqual([]);
});

test.each<[object, string]>([
  [{ title: "   " }, "title"],
  [{ stock: "0" }, "stock"],
  [{ stock: "2.5" }, "stock"],
  [{ stock: "many" }, "stock"],
  [{ stock: undefined }, "stock"],
  [{ closes: "2026-12-30T13:00" }, "closes"],
  [{ opens: "2026-12-01T14:00" }, "opens"],
  [{ conditions: "" }, "conditions"],
])("refuses %j", (change, field) => {
  expect(badFields(change)).toContain(field);
});

test("shows dates in Sri Lanka time", () => {
  const lateEvening = Date.UTC(2026, 11, 23, 20, 0);
  expect(dayLabel(0, lateEvening)).toBe("Thursday, 24 December");
  expect(localDateTime(lateEvening)).toBe("2026-12-24T01:30");
  expect(localDayAt(1, "14:00", lateEvening)).toBe("2026-12-25T14:00");
});

test("a claim code works once", () => {
  expect(checkClaim("k7m 4qx").status).toBe("valid");
  expect(checkClaim("K7M 4QX", new Set(["K7M4QX"])).title).toBe("Already used");
  expect(checkClaim("constructor").status).toBe("refused");
  expect(checkClaim("toString").status).toBe("refused");
});
