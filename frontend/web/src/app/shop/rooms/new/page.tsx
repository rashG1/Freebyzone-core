import type { Metadata } from "next";
import { RoomForm } from "@/components/dashboard/room-form";
import { requireShop } from "@/lib/api/mine";
import { getPlans } from "@/lib/api/public";

export const metadata: Metadata = { title: "Ask for a room" };

export default async function NewRoomPage() {
  const shop = await requireShop("/shop/rooms/new");
  return (
    <>
      <div className="flex max-w-2xl flex-col gap-1">
        <h1 className="text-5xl">Ask for a room</h1>
        <p>An admin reviews every room. After that you run it yourself: pictures, colour, text and offers.</p>
      </div>
      <RoomForm plans={await getPlans()} shop={shop} />
    </>
  );
}
