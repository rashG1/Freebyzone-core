import { done, gatewayError, readInput } from "@/lib/auth-api";
import { sendCodeSchema } from "@/lib/auth-schemas";
import { callGateway } from "@/lib/gateway";

export async function POST(request: Request) {
  const input = await readInput(request, sendCodeSchema);
  if (input.error) return input.error;
  const response = await callGateway("/api/auth/register/code", { method: "POST", json: input.data });
  return response?.ok ? done() : gatewayError(response);
}
