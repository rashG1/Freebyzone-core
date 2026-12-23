import { readInput, startSession } from "@/lib/auth-api";
import { registerSchema } from "@/lib/auth-schemas";

export async function POST(request: Request) {
  const input = await readInput(request, registerSchema);
  return input.error ?? startSession("/api/auth/register", input.data);
}
