import { z } from "zod";

const sendCodeResponse = z.object({ testMessage: z.string().max(300) });

export async function readTestMessage(response: Response, production = process.env.NODE_ENV === "production") {
  if (production) return undefined;
  const parsed = sendCodeResponse.safeParse(await response.json().catch(() => null));
  return parsed.success ? parsed.data.testMessage : undefined;
}
