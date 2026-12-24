import { callGateway } from "@/lib/gateway";

const ONE_YEAR = "public, max-age=31536000, immutable";

export async function GET(_request: Request, { params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const response = /^[0-9a-f-]{36}$/.test(id) ? await callGateway(`/api/images/${id}`) : null;
  if (!response?.ok) return new Response(null, { status: 404 });
  return new Response(response.body, { headers: { "Content-Type": "image/jpeg", "Cache-Control": ONE_YEAR } });
}
