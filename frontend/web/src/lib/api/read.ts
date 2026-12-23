import "server-only";
import { cookies } from "next/headers";
import type { z } from "zod";
import { callGateway } from "@/lib/gateway";
import { ACCESS_COOKIE } from "@/lib/session/cookies";

const NOT_FOR_THIS_PERSON = [400, 403, 404];

export async function readPublic<T>(path: string, type: z.ZodType<T>) {
  return read(path, type);
}

export async function readMine<T>(path: string, type: z.ZodType<T>) {
  return read(path, type, (await cookies()).get(ACCESS_COOKIE)?.value);
}

async function read<T>(path: string, type: z.ZodType<T>, accessToken?: string): Promise<T | null> {
  const response = await callGateway(`/api/${path}`, { accessToken });
  if (response && NOT_FOR_THIS_PERSON.includes(response.status)) return null;
  if (!response?.ok) throw new Error(`FreebyZone did not answer: ${response?.status ?? "no connection"}`);
  return type.parse(await response.json());
}
