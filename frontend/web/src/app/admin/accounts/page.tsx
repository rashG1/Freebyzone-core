import type { Metadata } from "next";
import { ReviewBoard, type ReviewAction } from "@/components/dashboard/review-board";
import { SampleNote } from "@/components/dashboard/sample-note";
import { getAccounts } from "@/lib/sample/admin";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "Review accounts" };

const actions: ReviewAction[] = [
  { label: "No problem", result: "No problem", look: "plain", needsNote: true },
  { label: "Warn", result: "Warned", look: "plain", needsNote: true },
  { label: "Suspend", result: "Suspended", look: "danger", needsNote: true },
];

export default async function ReviewAccountsPage() {
  await requireRole("/admin/accounts", ["ADMIN"]);
  return (
    <>
      <SampleNote />
      <ReviewBoard
        items={getAccounts()}
        columns={["Account", "Role", "Why it's here"]}
        actions={actions}
        words={{
          one: "1 account to review",
          many: "accounts to review",
          none: "Nothing left to review",
          intro: "The system only points these out. Nobody is suspended until you decide.",
        }}
        note={{ label: "Reason for your decision", missing: "Write a reason first." }}
      />
    </>
  );
}
