import { z } from "zod";

const dateTime = z.string().regex(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/, "Choose a date and time.");

export function offerSchema(now: string) {
  return z
    .object({
      kind: z.enum(["instant", "draw", "open"]),
      title: z.string().trim().min(1, "Enter a title.").max(40, "Use at most 40 characters."),
      stock: z.coerce.number("Enter a number.").int("Use a whole number.").min(1, "Use 1 or more.").max(100_000, "Use 100,000 or less.").optional(),
      opens: dateTime.refine((value) => value >= now, "Choose a time from now on."),
      closes: dateTime,
      conditions: z.string().trim().min(1, "Write at least one condition.").max(300, "Use at most 300 characters."),
      weekly: z.boolean(),
    })
    .refine((offer) => offer.closes > offer.opens, { path: ["closes"], message: "Close after it opens." })
    .refine((offer) => offer.kind === "open" || offer.stock !== undefined, { path: ["stock"], message: "Enter a number." });
}
