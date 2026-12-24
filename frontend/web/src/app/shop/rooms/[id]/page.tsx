import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { ConfirmButton } from "@/components/confirm-button";
import { Notice } from "@/components/dashboard/notice";
import { RoomForm } from "@/components/dashboard/room-form";
import { RoomPictures } from "@/components/dashboard/room-pictures";
import { RoomPlan } from "@/components/dashboard/room-plan";
import { getMyRooms, requireShop } from "@/lib/api/mine";
import { getPlans } from "@/lib/api/public";
import { roomState } from "@/lib/room-text";

export const metadata: Metadata = { title: "My room" };

export default async function MyRoomPage({ params }: PageProps<"/shop/rooms/[id]">) {
  const { id } = await params;
  await requireShop(`/shop/rooms/${id}`);
  const [rooms, plans] = await Promise.all([getMyRooms(), getPlans()]);
  const room = rooms.find((item) => item.id === id);
  if (!room) notFound();
  const { title, text, tone } = roomState(room, plans);

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-5xl wrap-anywhere">{room.name}</h1>
        {room.open && (
          <Link href={`/rooms/${room.link}`} className="btn border-2 border-ink">
            See my room
          </Link>
        )}
      </div>
      <Notice title={title} tone={tone}>
        <p className="wrap-anywhere">{text}</p>
      </Notice>
      {room.status !== "SUSPENDED" && (
        <>
          <RoomForm room={room} />
          <RoomPictures room={room} />
          {!room.requestedPlan && <RoomPlan room={room} plans={plans} />}
        </>
      )}
      <section className="flex max-w-xl flex-col gap-3 border-t border-line pt-5">
        <h2 className="text-3xl">Delete this room</h2>
        <p>Its page and pictures are deleted. Its offers stay open on the common dashboard.</p>
        <ConfirmButton
          label="Delete room"
          question={`Delete "${room.name}"? You can't undo this.`}
          yes="Yes, delete it"
          path={`rooms/${room.id}`}
          next="/shop/rooms"
        />
      </section>
    </>
  );
}
