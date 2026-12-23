import "server-only";
import { env } from "@/lib/env";

type GatewayRequest = {
  method?: string;
  json?: unknown;
  body?: BodyInit;
  contentType?: string | null;
  accessToken?: string;
};

export async function callGateway(path: string, request: GatewayRequest = {}): Promise<Response | null> {
  const headers = new Headers({
    Accept: "application/json",
    "X-Correlation-Id": crypto.randomUUID(),
  });
  if (request.json !== undefined) headers.set("Content-Type", "application/json");
  else if (request.contentType) headers.set("Content-Type", request.contentType);
  if (request.accessToken) headers.set("Authorization", `Bearer ${request.accessToken}`);

  try {
    return await fetch(`${env.gatewayUrl}${path}`, {
      method: request.method ?? "GET",
      headers,
      body: request.json !== undefined ? JSON.stringify(request.json) : request.body,
      cache: "no-store",
      redirect: "manual",
      signal: AbortSignal.timeout(env.gatewayTimeoutMs),
    });
  } catch {
    return null;
  }
}
