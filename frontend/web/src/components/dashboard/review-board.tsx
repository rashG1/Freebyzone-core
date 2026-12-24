"use client";

import { useRouter } from "next/navigation";
import { useRef, useState } from "react";
import { FormMessage } from "@/components/form-message";
import { TextArea } from "@/components/text-area";
import { useAction } from "@/components/use-action";

export type ReviewAction = {
  label: string;
  result: string;
  look: "main" | "plain" | "danger";
  needsNote?: boolean;
  warning?: string;
  method: "POST" | "DELETE";
  path: string;
  decision?: string;
};

export type ReviewItem = {
  id: string;
  name: string;
  columns: string[];
  facts: { label: string; text: string; href?: string }[];
  actions: ReviewAction[];
};

type ReviewBoardProps = { items: ReviewItem[]; columns: string[]; noteLabel?: string };

const looks = {
  main: "bg-royal text-white",
  plain: "border-2 border-royal bg-white text-royal",
  danger: "border-2 border-lotus bg-white text-lotus",
};

export function ReviewBoard({ items, columns, noteLabel }: ReviewBoardProps) {
  const router = useRouter();
  const { busy, problem, send, setProblem } = useAction();
  const panel = useRef<HTMLElement>(null);
  const [chosen, setChosen] = useState("");
  const [note, setNote] = useState("");
  const [missing, setMissing] = useState(false);
  const [asking, setAsking] = useState<ReviewAction>();
  const [done, setDone] = useState("");

  const selected = items.find((item) => item.id === chosen) ?? items[0];

  function select(id: string) {
    setChosen(id);
    setNote("");
    setMissing(false);
    setAsking(undefined);
    setProblem(undefined);
    setDone("");
  }

  async function run(action: ReviewAction, name: string) {
    if (action.needsNote && !note.trim()) return setMissing(true);
    if (action.warning && asking !== action) return setAsking(action);
    const body = action.decision ? { decision: action.decision, note: note.trim() || null } : undefined;
    if (!(await send(action.method, action.path, body))) return;
    select("");
    setDone(`${name}: ${action.result}`);
    router.refresh();
  }

  return (
    <>
      <p role="status" className={done ? "rounded-xl bg-royal-tint p-4 font-semibold" : "sr-only"}>
        {done}
      </p>
      {selected && (
        <div className="flex flex-col gap-7 xl:flex-row xl:items-start">
          <div className="min-w-0 overflow-x-auto xl:flex-3" tabIndex={0} role="region" aria-label="List">
            <table className="w-full min-w-[480px] text-left">
              <thead>
                <tr className="border-b border-royal-line">
                  {columns.map((column) => (
                    <th key={column} scope="col" className="px-2 py-3">
                      {column}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {items.map((item) => (
                  <tr key={item.id} className={`border-b border-royal-line last:border-0 ${item === selected ? "bg-royal-tint" : ""}`}>
                    <th scope="row" className="py-1">
                      <button
                        type="button"
                        onClick={() => {
                          select(item.id);
                          panel.current?.scrollIntoView({ block: "nearest" });
                        }}
                        aria-pressed={item === selected}
                        className="min-h-11 px-2 text-left font-bold text-royal underline wrap-anywhere"
                      >
                        {item.name}
                      </button>
                    </th>
                    {item.columns.map((value, index) => (
                      <td key={columns[index + 1]} className="px-2 py-1">
                        {value}
                      </td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <section ref={panel} aria-labelledby="selected" className="flex min-w-0 flex-col gap-4 rounded-xl bg-royal-tint p-5 xl:sticky xl:top-4 xl:flex-2">
            <h2 id="selected" className="text-3xl wrap-anywhere">
              {selected.name}
            </h2>
            <dl className="flex flex-col gap-2.5">
              {selected.facts.map(({ label, text, href }) => (
                <div key={label}>
                  <dt className="text-sm font-semibold">{label}</dt>
                  <dd className="wrap-anywhere">
                    {href ? (
                      <a href={href} className="text-royal underline">
                        {text}
                      </a>
                    ) : (
                      text
                    )}
                  </dd>
                </div>
              ))}
            </dl>
            {noteLabel && selected.actions.some((action) => action.needsNote) && (
              <TextArea
                id="note"
                label={noteLabel}
                maxLength={300}
                value={note}
                onChange={(event) => {
                  setNote(event.target.value);
                  setMissing(false);
                }}
                error={missing ? "Write a reason first, so they know what to do." : undefined}
              />
            )}
            <FormMessage text={problem} />
            {asking ? (
              <div role="group" aria-label={asking.label} className="flex flex-col gap-3">
                <p className="font-semibold">{asking.warning}</p>
                <div className="flex flex-wrap gap-2.5">
                  <button type="button" autoFocus onClick={() => setAsking(undefined)} className={`btn flex-1 ${looks.plain}`}>
                    Cancel
                  </button>
                  <button type="button" disabled={busy} onClick={() => run(asking, selected.name)} className="btn flex-1 bg-lotus text-white">
                    Yes, {asking.label.toLowerCase()}
                  </button>
                </div>
              </div>
            ) : (
              <div className="flex flex-wrap gap-2.5">
                {selected.actions.map((action) => (
                  <button key={action.label} type="button" disabled={busy} onClick={() => run(action, selected.name)} className={`btn flex-1 whitespace-nowrap ${looks[action.look]}`}>
                    {action.label}
                  </button>
                ))}
              </div>
            )}
          </section>
        </div>
      )}
    </>
  );
}
