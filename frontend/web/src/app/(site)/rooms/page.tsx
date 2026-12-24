import type { Metadata } from "next";
import Link from "next/link";
import { Pager } from "@/components/pager";
import { RoomCard } from "@/components/room-card";
import { getRooms } from "@/lib/api/public";
import { pageNumber, pathWith } from "@/lib/query";

export const metadata: Metadata = { title: "Shop rooms", description: "Shops with their own room on FreebyZone." };

export default async function RoomsPage({ searchParams }: PageProps<"/rooms">) {
  const page = pageNumber((await searchParams).page);
  const rooms = await getRooms(page);

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-6 px-4 py-8">
      <div className="flex max-w-2xl flex-col gap-2">
        <h1 className="text-5xl">Shop rooms</h1>
        <p>These shops have their own room with all their offers in one place. A room never changes who wins a draw or gets an offer.</p>
      </div>
      {rooms.items.length > 0 ? (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {rooms.items.map((room) => (
            <RoomCard key={room.link} room={room} />
          ))}
        </div>
      ) : (
        <p>
          No rooms are open yet.{" "}
          <Link href="/" className="font-semibold text-link underline">
            See all offers
          </Link>
        </p>
      )}
      <Pager page={page} more={rooms.more} link={(next) => pathWith("/rooms", { page: next })} />
    </div>
  );
}
