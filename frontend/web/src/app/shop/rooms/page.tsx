import type { Metadata } from "next";
import Link from "next/link";
import { RoomPicture } from "@/components/room-picture";
import { getMyRooms, requireShop } from "@/lib/api/mine";
import { getPlans } from "@/lib/api/public";
import { roomState } from "@/lib/room-text";

export const metadata: Metadata = { title: "My rooms" };

export default async function MyRoomsPage() {
  await requireShop("/shop/rooms");
  const [rooms, plans] = await Promise.all([getMyRooms(), getPlans()]);

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex max-w-2xl flex-col gap-1">
          <h1 className="text-5xl">My rooms</h1>
          <p>A room is your own page, with your pictures, your colour and all your offers.</p>
        </div>
        <Link href="/shop/rooms/new" className="btn bg-lotus text-white">
          Ask for a room
        </Link>
      </div>
      {rooms.length === 0 && <p>You don&apos;t have a room yet. Choose a plan, and an admin will review your request.</p>}
      <div className="grid gap-5 lg:grid-cols-2">
        {rooms.map((room) => {
          const { title, text } = roomState(room, plans);
          return (
            <Link key={room.id} href={`/shop/rooms/${room.id}`} className="flex flex-col overflow-hidden rounded-xl bg-tint sm:flex-row">
              <RoomPicture room={room} sizes="(min-width: 640px) 220px, 100vw" className="aspect-[2/1] w-full sm:aspect-auto sm:w-44 sm:shrink-0" />
              <div className="flex min-w-0 flex-1 flex-col gap-1.5 p-4">
                <h2 className="text-3xl wrap-anywhere">{room.name}</h2>
                <p className="font-bold">{title}</p>
                <p className="text-[15px] wrap-anywhere">{text}</p>
              </div>
            </Link>
          );
        })}
      </div>
    </>
  );
}
