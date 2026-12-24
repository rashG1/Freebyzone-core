import { z } from "zod";
import { roomColors } from "@/lib/api/types";
import { phone } from "@/lib/auth-schemas";

const words = (name: string, min: number, max: number) =>
  z.string().trim().min(min, `Write at least ${min} letters for the ${name}.`).max(max, `Use at most ${max} letters.`);

export const shopSchema = z.object({
  name: words("name", 2, 60),
  about: words("description", 10, 300),
  place: words("address", 3, 120),
  phone,
});

export const roomSchema = z.object({
  name: words("name", 2, 60),
  about: words("description", 10, 500),
  link: z
    .string()
    .trim()
    .toLowerCase()
    .regex(/^[a-z0-9][a-z0-9-]{1,38}[a-z0-9]$/, "Use 3 to 40 small letters, numbers or dashes, such as lake-road-cafe."),
  color: z.enum(roomColors, "Choose a colour."),
});

export const linkFrom = (name: string) =>
  name
    .toLowerCase()
    .normalize("NFKD")
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 40);
