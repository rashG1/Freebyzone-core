import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { OfferList } from "@/components/offer-list";
import { Photo } from "@/components/photo";
import { RoomPicture } from "@/components/room-picture";
import { getOffers, getRoom } from "@/lib/api/public";
import { roomLooks } from "@/lib/looks";
import { pageNumber, pathWith } from "@/lib/query";

export async function generateMetadata({ params }: PageProps<"/rooms/[link]">): Promise<Metadata> {
  const room = await getRoom((await params).link);
  return room ? { title: room.name, description: room.about } : {};
}

export default async function RoomPage({ params, searchParams }: PageProps<"/rooms/[link]">) {
  const room = await getRoom((await params).link);
  if (!room) notFound();
  const page = pageNumber((await searchParams).page);
  const offers = await getOffers({ roomId: room.id, page });
  const pictures = room.images.filter((id) => id !== room.bannerId);

  return (
    <>
      <section className={`text-white ${roomLooks[room.color].band}`}>
        <div className="mx-auto flex max-w-page flex-col-reverse md:grid md:min-h-80 md:grid-cols-2 xl:pr-4">
          <div className="flex min-w-0 flex-col justify-center gap-3 px-4 py-8 md:pr-10">
            <h1 className="text-6xl wrap-anywhere">{room.name}</h1>
            <p className="wrap-anywhere">{room.about}</p>
            <p className="text-[15px]">
              {room.shop.name}, {room.shop.place}
            </p>
            <a href={`tel:${room.shop.phone}`} className="flex min-h-11 items-center self-start font-semibold underline">
              Call {room.shop.phone}
            </a>
          </div>
          <RoomPicture room={room} sizes="(min-width: 768px) 576px, 100vw" className="aspect-[2/1] w-full md:aspect-auto md:h-full" />
        </div>
      </section>
      <div className="mx-auto flex w-full max-w-page flex-col gap-6 px-4 py-8">
        <h2 className="text-3xl">Offers in this room</h2>
        {offers.items.length > 0 ? (
          <OfferList offers={offers} page={page} link={(next) => pathWith(`/rooms/${room.link}`, { page: next })} />
        ) : (
          <p>This room has no open offers right now.</p>
        )}
        {pictures.length > 0 && (
          <section className="flex flex-col gap-4 pt-2">
            <h2 className="text-3xl">Pictures</h2>
            <ul className="grid grid-cols-2 gap-3 md:grid-cols-3 lg:grid-cols-4">
              {pictures.map((id, index) => (
                <li key={id}>
                  <Photo id={id} alt={`Picture ${index + 1} from ${room.name}`} sizes="(min-width: 1024px) 280px, 50vw" className="aspect-[4/3] w-full rounded-xl" />
                </li>
              ))}
            </ul>
          </section>
        )}
      </div>
    </>
  );
}
