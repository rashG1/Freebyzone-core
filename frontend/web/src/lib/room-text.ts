import type { Plan, Room } from "@/lib/api/types";
import { dateLabel } from "@/lib/dates";

type RoomState = { title: string; text: string; tone: "info" | "problem" | "good" };

const planName = (plans: Record<string, Plan>, code: string | null) => (code && plans[code]?.name) || code || "";

const sentences = (...parts: (string | null)[]) => parts.filter(Boolean).join(" ");

export function roomState(room: Room, plans: Record<string, Plan>): RoomState {
  const request = room.requestedPlan && `Your request for the ${planName(plans, room.requestedPlan)} plan is waiting for an admin.`;
  switch (room.status) {
    case "PENDING":
      return { title: "Waiting for an admin", text: sentences(request, "You can add pictures while you wait."), tone: "info" };
    case "REFUSED":
      return request
        ? { title: "Waiting for an admin", text: request, tone: "info" }
        : { title: "Not accepted yet", text: sentences(room.reviewNote, "Correct your room, then ask again."), tone: "problem" };
    case "SUSPENDED":
      return { title: "Closed by an admin", text: sentences(room.reviewNote), tone: "problem" };
    case "ACTIVE":
      return room.open
        ? {
            title: "Your room is open",
            text: sentences(`${planName(plans, room.plan)} plan until ${dateLabel(room.planEndsAt ?? room.createdAt)}.`, request || room.reviewNote),
            tone: "good",
          }
        : {
            title: "Your plan has ended",
            text: sentences(
              "Customers can't see this room now. Its offers still run on the common dashboard.",
              request || "Renew the plan to open the room again.",
            ),
            tone: "problem",
          };
  }
}
