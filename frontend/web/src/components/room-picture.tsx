import { Photo } from "@/components/photo";
import { roomLooks } from "@/lib/looks";
import type { RoomColor } from "@/lib/api/types";

type RoomPictureProps = { room: { bannerId: string | null; color: RoomColor; name: string }; sizes: string; className?: string };

export function RoomPicture({ room, sizes, className = "" }: RoomPictureProps) {
  if (room.bannerId) return <Photo id={room.bannerId} alt={`Banner of ${room.name}`} sizes={sizes} className={className} />;
  return (
    <svg viewBox="0 0 358 190" preserveAspectRatio="xMidYMid slice" aria-hidden="true" className={`${roomLooks[room.color].band} ${className}`}>
      <circle cx="286" cy="34" r="118" fill="#fff" opacity=".14" />
      <rect x="66" y="82" width="226" height="120" fill="#fff" opacity=".9" />
      <path d="M52 42h254l20 44a22 22 0 0 1-44 0 22 22 0 0 1-41 0 22 22 0 0 1-41 0 22 22 0 0 1-42 0 22 22 0 0 1-41 0 22 22 0 0 1-41 0 22 22 0 0 1-44 0z" fill="#ffd23f" />
      <rect x="88" y="124" width="104" height="70" rx="3" fill="#231018" opacity=".8" />
      <rect x="216" y="122" width="52" height="80" rx="3" fill="#231018" />
      <circle cx="258" cy="164" r="3.5" fill="#ffd23f" />
    </svg>
  );
}
