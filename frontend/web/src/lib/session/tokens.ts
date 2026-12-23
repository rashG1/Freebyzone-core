import { z } from "zod";

const tokenResponse = z.object({
  accessToken: z.string().min(1),
  refreshToken: z.string().min(1),
  expiresInSeconds: z.number().positive(),
});

export type Tokens = z.infer<typeof tokenResponse>;

export async function readTokens(response: Response): Promise<Tokens | null> {
  const parsed = tokenResponse.safeParse(await response.json().catch(() => null));
  return parsed.success ? parsed.data : null;
}
