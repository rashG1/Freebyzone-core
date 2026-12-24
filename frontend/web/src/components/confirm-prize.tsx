"use client";

import { useRouter } from "next/navigation";
import { FormMessage } from "@/components/form-message";
import { useAction } from "@/components/use-action";

export function ConfirmPrize({ offerId }: { offerId: string }) {
  const router = useRouter();
  const { busy, problem, send } = useAction();

  async function confirm() {
    if (await send("POST", `claims/${offerId}/confirm`)) router.refresh();
  }

  return (
    <div className="flex flex-col gap-3">
      <button type="button" onClick={confirm} disabled={busy} className="btn self-start bg-ink text-white">
        {busy ? "Confirming" : "Yes, I want my prize"}
      </button>
      <FormMessage text={problem} />
    </div>
  );
}
