import { z } from "zod";
import { normalizePhone } from "@/lib/phone";

export const phone = z
  .string()
  .transform(normalizePhone)
  .pipe(z.string().regex(/^\+[1-9]\d{7,14}$/, "Enter a phone number like 077 555 0123."));

export const sendCodeSchema = z.object({ phone });

export const registerSchema = z.object({
  phone,
  code: z.string().trim().regex(/^\d{6}$/, "Enter the 6 numbers from the SMS."),
  name: z.string().trim().min(1, "Enter your name.").max(100, "Use at most 100 characters."),
  password: z
    .string()
    .min(15, "Use at least 15 characters.")
    .max(128, "Use at most 128 characters.")
    .refine((value) => value.trim().length > 0, "Use at least 15 characters."),
});

export const loginSchema = z.object({
  phone,
  password: z.string().min(1, "Enter your password.").max(128, "Phone number or password is wrong."),
});
