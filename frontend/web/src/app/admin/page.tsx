import type { Metadata } from "next";
import { ReviewBoard, type ReviewAction } from "@/components/dashboard/review-board";
import { SampleNote } from "@/components/dashboard/sample-note";
import { getApplications, weekNumbers } from "@/lib/sample/admin";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "Approve shops" };

const actions: ReviewAction[] = [
  { label: "Approve", result: "Approved", look: "main" },
  { label: "Ask for details", result: "Asked for details", look: "plain", needsNote: true },
];

export default async function ApproveShopsPage() {
  await requireRole("/admin", ["ADMIN"]);
  return (
    <>
      <SampleNote />
      <ReviewBoard
        items={getApplications()}
        columns={["Shop", "Type", "Applied"]}
        actions={actions}
        words={{
          one: "1 shop is waiting",
          many: "shops are waiting",
          none: "No shops waiting",
          intro: "A shop can't publish offers until you approve it.",
        }}
        note={{ label: "Message to the shop", missing: "Write what you need from the shop." }}
      />
      <section className="flex flex-col gap-4 rounded-xl bg-royal p-5 text-white">
        <h2 className="text-3xl">FreebyZone this week</h2>
        <dl className="grid grid-cols-2 gap-5 lg:grid-cols-4">
          {weekNumbers.map(({ value, label }) => (
            <div key={label} className="flex flex-col-reverse justify-end">
              <dt className="text-[15px]">{label}</dt>
              <dd className="font-display text-5xl font-bold leading-none">{value}</dd>
            </div>
          ))}
        </dl>
      </section>
    </>
  );
}
