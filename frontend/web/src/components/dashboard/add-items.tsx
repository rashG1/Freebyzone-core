"use client";

import { useRouter } from "next/navigation";
import { FormMessage } from "@/components/form-message";
import { useAction } from "@/components/use-action";
import type { MyOffer } from "@/lib/api/types";
import { detailsOf } from "@/lib/offer-form";

const MORE = 5;

export function AddItems({ mine }: { mine: MyOffer }) {
  const router = useRouter();
  const { busy, problem, send } = useAction();

  async function add() {
    const details = detailsOf(mine);
    if (await send("PUT", `offers/${mine.offer.id}`, { ...details, stock: (details.stock ?? 0) + MORE })) router.refresh();
  }

  return (
    <div className="flex flex-col gap-2">
      <button type="button" onClick={add} disabled={busy} className="btn self-start bg-ink text-white">
        Add {MORE} more
      </button>
      <FormMessage text={problem} />
    </div>
  );
}
