import type { Metadata } from "next";
import { ReviewBoard, type ReviewItem } from "@/components/dashboard/review-board";
import { Tabs } from "@/components/dashboard/tabs";
import { Pager } from "@/components/pager";
import { roomActions } from "@/lib/admin-actions";
import { getRoomsByStatus, getWaitingRooms } from "@/lib/api/admin";
import { getPlans } from "@/lib/api/public";
import type { Plan, Room } from "@/lib/api/types";
import { dateLabel } from "@/lib/dates";
import { oneOf, pageNumber, pathWith } from "@/lib/query";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "Rooms" };

const lists = ["WAITING", "ACTIVE", "REFUSED", "SUSPENDED"] as const;
const names: Record<(typeof lists)[number], string> = { WAITING: "Waiting", ACTIVE: "Approved", REFUSED: "Refused", SUSPENDED: "Suspended" };

function itemOf(room: Room, plans: Record<string, Plan>): ReviewItem {
  const plan = (code: string | null) => (code ? (plans[code]?.name ?? code) : "None");
  return {
    id: room.id,
    name: room.name,
    columns: [room.shopName, plan(room.requestedPlan ?? room.plan)],
    facts: [
      { label: "Shop", text: room.shopName, href: `/shops/${room.shopId}` },
      { label: "About", text: room.about },
      { label: "Link", text: `/rooms/${room.link}`, href: room.open ? `/rooms/${room.link}` : undefined },
      { label: "Pictures", text: `${room.images.length} of ${room.imageLimit}` },
      ...(room.requestedPlan ? [{ label: "Asks for", text: `${plan(room.requestedPlan)} plan` }] : []),
      ...(room.plan && room.planEndsAt ? [{ label: "Plan now", text: `${plan(room.plan)} until ${dateLabel(room.planEndsAt)}` }] : []),
      ...(room.reviewNote ? [{ label: "Last message to the shop", text: room.reviewNote }] : []),
    ],
    actions: roomActions(room),
  };
}

export default async function AdminRoomsPage({ searchParams }: PageProps<"/admin/rooms">) {
  await requireRole("/admin/rooms", ["ADMIN"]);
  const query = await searchParams;
  const list = oneOf(query.status, lists) ?? "WAITING";
  const page = pageNumber(query.page);
  const [rooms, plans] = await Promise.all([list === "WAITING" ? getWaitingRooms(page) : getRoomsByStatus(list, page), getPlans()]);
  const link = (values: object) => pathWith("/admin/rooms", { status: list.toLowerCase(), ...values });

  return (
    <>
      <div className="flex flex-col gap-1">
        <h1 className="text-5xl">Rooms</h1>
        <p>Approve a request, and the room opens at once with the plan the shop asked for.</p>
      </div>
      <Tabs label="Status" tabs={lists.map((id) => ({ label: names[id], href: pathWith("/admin/rooms", { status: id.toLowerCase() }), current: id === list }))} />
      {rooms.items.length === 0 && <p>{list === "WAITING" ? "No rooms are waiting." : "No rooms here."}</p>}
      <ReviewBoard key={list} items={rooms.items.map((room) => itemOf(room, plans))} columns={["Room", "Shop", "Plan"]} noteLabel="Message to the shop" />
      <Pager page={page} more={rooms.more} link={(next) => link({ page: next })} />
    </>
  );
}
