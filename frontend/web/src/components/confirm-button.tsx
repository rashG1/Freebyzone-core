"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import { FormMessage } from "@/components/form-message";
import { useAction } from "@/components/use-action";

type ConfirmButtonProps = { label: string; question: string; yes: string; path: string; next?: string };

export function ConfirmButton({ label, question, yes, path, next }: ConfirmButtonProps) {
  const router = useRouter();
  const { busy, problem, send } = useAction();
  const [asking, setAsking] = useState(false);

  async function remove() {
    if (!(await send("DELETE", path))) return;
    setAsking(false);
    if (next) router.push(next);
    router.refresh();
  }

  if (!asking) {
    return (
      <button type="button" onClick={() => setAsking(true)} className="btn self-start border-2 border-link text-link">
        {label}
      </button>
    );
  }

  return (
    <div role="group" aria-label={label} className="flex flex-col gap-3 rounded-xl bg-tint p-4">
      <p className="font-semibold">{question}</p>
      <FormMessage text={problem} />
      <div className="flex flex-wrap gap-2.5">
        <button type="button" autoFocus onClick={() => setAsking(false)} className="btn border-2 border-ink bg-white">
          Keep it
        </button>
        <button type="button" disabled={busy} onClick={remove} className="btn bg-lotus text-white">
          {yes}
        </button>
      </div>
    </div>
  );
}
