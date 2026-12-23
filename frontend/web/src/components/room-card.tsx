import Link from "next/link";
import { RoomPicture } from "@/components/room-picture";
import type { RoomCard as Room } from "@/lib/api/types";
import { roomLooks } from "@/lib/looks";

export function RoomCard({ room }: { room: Room }) {
  return (
    <Link href={`/rooms/${room.link}`} className={`flex flex-col overflow-hidden rounded-xl text-white ${roomLooks[room.color].band}`}>
      <RoomPicture room={room} sizes="(min-width: 1024px) 370px, (min-width: 640px) 50vw, 100vw" className="aspect-[2/1] w-full" />
      <div className="flex flex-1 flex-col gap-1 p-4">
        <h3 className="font-display text-3xl font-bold leading-none wrap-anywhere">{room.name}</h3>
        <p className="line-clamp-2 text-[15px]">{room.about}</p>
        <p className="mt-auto pt-2 text-sm">
          {room.place}
          {room.featured && ", featured room"}
        </p>
      </div>
    </Link>
  );
}
