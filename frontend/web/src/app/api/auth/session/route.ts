import { NextResponse } from "next/server";
import { getSessionStatus } from "@/lib/session/server";

export async function GET() {
  return NextResponse.json({ status: await getSessionStatus() }, { headers: { "Cache-Control": "no-store" } });
}
