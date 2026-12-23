import { done, gatewayError, readInput } from "@/lib/auth-api";
import { sendCodeSchema } from "@/lib/auth-schemas";
import { callGateway } from "@/lib/gateway";
import { readTestMessage } from "@/lib/test-message";

export async function POST(request: Request) {
  const input = await readInput(request, sendCodeSchema);
  if (input.error) return input.error;
  const response = await callGateway("/api/auth/register/code", { method: "POST", json: input.data });
  if (!response?.ok) return gatewayError(response);
  return done({ testMessage: await readTestMessage(response) });
}
