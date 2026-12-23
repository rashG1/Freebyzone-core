import "server-only";
import { z } from "zod";

const schema = z.object({
  GATEWAY_URL: z.url({ protocol: /^https?$/ }).default("http://localhost:8080"),
  GATEWAY_TIMEOUT_MS: z.coerce.number().int().positive().default(8000),
});

const values = schema.parse({
  GATEWAY_URL: process.env.GATEWAY_URL || undefined,
  GATEWAY_TIMEOUT_MS: process.env.GATEWAY_TIMEOUT_MS || undefined,
});

export const env = {
  gatewayUrl: values.GATEWAY_URL.replace(/\/+$/, ""),
  gatewayTimeoutMs: values.GATEWAY_TIMEOUT_MS,
};
