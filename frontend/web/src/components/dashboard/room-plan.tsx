"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import { PlanChoice } from "@/components/dashboard/plan-choice";
import { FormMessage } from "@/components/form-message";
import { useAction } from "@/components/use-action";
import type { Plan, Room } from "@/lib/api/types";

export function RoomPlan({ room, plans }: { room: Room; plans: Record<string, Plan> }) {
  const router = useRouter();
  const { busy, problem, send } = useAction();
  const [plan, setPlan] = useState(room.plan ?? Object.keys(plans).find((code) => plans[code]?.ownRoom) ?? "");

  async function ask() {
    if (await send("POST", `rooms/${room.id}/plan`, { plan })) router.refresh();
  }

  return (
    <section className="flex max-w-4xl flex-col gap-4 border-t border-line pt-5">
      <h2 className="text-3xl">Plan</h2>
      <PlanChoice legend={room.plan ? "Renew or change your plan" : "Ask again"} plans={plans} chosen={plan} onChoose={setPlan} />
      <FormMessage text={problem} />
      <button type="button" onClick={ask} disabled={busy} className="btn self-start bg-ink text-white">
        {busy ? "Sending" : room.plan === plan ? "Ask to renew" : "Ask for this plan"}
      </button>
    </section>
  );
}
