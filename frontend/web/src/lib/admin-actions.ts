import type { ReviewAction } from "@/components/dashboard/review-board";
import type { AdminUser, Room, Shop } from "@/lib/api/types";

const decide = (path: string, decision: string, action: Omit<ReviewAction, "method" | "path" | "decision">): ReviewAction => ({
  method: "POST",
  path: `${path}/decision`,
  decision,
  ...action,
});

const answers = (path: string) => [
  decide(path, "APPROVE", { label: "Approve", result: "approved", look: "main" }),
  decide(path, "REFUSE", { label: "Refuse", result: "refused", look: "plain", needsNote: true }),
];

const remove = (path: string, warning: string): ReviewAction => ({
  method: "DELETE",
  path,
  label: "Delete",
  result: "deleted",
  look: "danger",
  warning,
});

export function shopActions(shop: Shop): ReviewAction[] {
  const path = `admin/shops/${shop.id}`;
  const byStatus: Record<Shop["status"], ReviewAction[]> = {
    PENDING: answers(path),
    REFUSED: [],
    APPROVED: [decide(path, "SUSPEND", { label: "Suspend", result: "suspended", look: "plain", needsNote: true })],
    SUSPENDED: [decide(path, "RESTORE", { label: "Open again", result: "open again", look: "main" })],
  };
  return [
    ...byStatus[shop.status],
    remove(path, "Delete this shop with its rooms and offers? Unused codes stop working. You can't undo this."),
  ];
}

export function roomActions(room: Room): ReviewAction[] {
  const path = `admin/rooms/${room.id}`;
  return [
    ...(room.requestedPlan ? answers(path) : []),
    ...(room.status === "ACTIVE" ? [decide(path, "SUSPEND", { label: "Suspend", result: "suspended", look: "plain", needsNote: true })] : []),
    ...(room.status === "SUSPENDED" ? [decide(path, "RESTORE", { label: "Open again", result: "open again", look: "main" })] : []),
    remove(path, "Delete this room and its pictures? Its offers move to the common dashboard. You can't undo this."),
  ];
}

export function userActions(user: AdminUser): ReviewAction[] {
  if (user.roles.includes("ADMIN")) return [];
  const path = `auth/admin/users/${user.id}`;
  return [
    user.status === "ACTIVE"
      ? {
          method: "POST",
          path: `${path}/suspend`,
          label: "Suspend",
          result: "suspended",
          look: "plain",
          warning: "Suspend this account? They are logged out and can't log in until you open it again.",
        }
      : { method: "POST", path: `${path}/restore`, label: "Open again", result: "open again", look: "main" },
    remove(path, "Delete this account? Their shop, rooms and offers are deleted too. You can't undo this."),
  ];
}
