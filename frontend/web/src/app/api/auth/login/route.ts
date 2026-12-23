import { readInput, startSession } from "@/lib/auth-api";
import { loginSchema } from "@/lib/auth-schemas";

export async function POST(request: Request) {
  const input = await readInput(request, loginSchema);
  return input.error ?? startSession("/api/auth/login", input.data);
}
