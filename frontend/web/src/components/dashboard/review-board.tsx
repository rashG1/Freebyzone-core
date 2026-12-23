"use client";

import { useState } from "react";

export type ReviewItem = {
  id: string;
  name: string;
  columns: string[];
  story?: string;
  points: { text: string; ok?: boolean }[];
};
export type ReviewList = [ReviewItem, ...ReviewItem[]];
export type ReviewAction = { label: string; result: string; look: "main" | "plain" | "danger"; needsNote?: boolean };

type ReviewBoardProps = {
  items: ReviewList;
  columns: string[];
  actions: ReviewAction[];
  words: { one: string; many: string; none: string; intro: string };
  note: { label: string; missing: string };
};

const looks = {
  main: "bg-royal text-white",
  plain: "border-2 border-royal bg-white text-royal",
  danger: "bg-lotus text-white",
};

export function ReviewBoard({ items, columns, actions, words, note }: ReviewBoardProps) {
  const [selectedId, setSelectedId] = useState(items[0].id);
  const [results, setResults] = useState<Record<string, string>>({});
  const [text, setText] = useState("");
  const [error, setError] = useState(false);

  const selected = items.find((item) => item.id === selectedId) ?? items[0];
  const waiting = items.filter((item) => !results[item.id]).length;
  const result = results[selected.id];

  function select(id: string) {
    setSelectedId(id);
    setText("");
    setError(false);
  }

  function decide(action: ReviewAction) {
    if (action.needsNote && !text.trim()) return setError(true);
    setResults({ ...results, [selected.id]: action.result });
    setText("");
    setError(false);
  }

  return (
    <>
      <div className="flex flex-col gap-1">
        <h1 className="text-5xl" aria-live="polite">
          {waiting === 0 ? words.none : waiting === 1 ? words.one : `${waiting} ${words.many}`}
        </h1>
        <p>{words.intro}</p>
      </div>
      <div className="flex flex-col gap-7 xl:flex-row xl:items-start">
        <div className="min-w-0 overflow-x-auto xl:flex-3" tabIndex={0} role="region" aria-label="Waiting list">
          <table className="w-full min-w-[540px] text-left">
            <thead>
              <tr className="border-b border-royal-line">
                {[...columns, "Decision"].map((column) => (
                  <th key={column} scope="col" className="py-3 pr-3">
                    {column}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {items.map((item) => (
                <tr key={item.id} className={`border-b border-royal-line last:border-0 ${item.id === selected.id ? "bg-royal-tint" : ""}`}>
                  <th scope="row" className="py-1 pr-3">
                    <button
                      type="button"
                      onClick={() => select(item.id)}
                      aria-pressed={item.id === selected.id}
                      className="min-h-11 px-2 text-left font-bold text-royal underline"
                    >
                      {item.name}
                    </button>
                  </th>
                  {item.columns.map((value) => (
                    <td key={value} className="py-1 pr-3">
                      {value}
                    </td>
                  ))}
                  <td className="py-1 pr-3 font-bold">{results[item.id] ?? "Waiting"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <section aria-labelledby="selected" className="flex min-w-0 flex-col gap-4 rounded-xl bg-royal-tint p-5 xl:flex-2">
          <h2 id="selected" className="text-3xl">
            {selected.name}
          </h2>
          {selected.story && <p>{selected.story}</p>}
          <ul className="flex flex-col gap-2.5">
            {selected.points.map(({ text: point, ok }) => (
              <li key={point} className="flex gap-2.5">
                <PointMark ok={ok} />
                <span>{point}</span>
              </li>
            ))}
          </ul>
          {result ? (
            <div role="status" className="flex flex-wrap items-center justify-between gap-2.5">
              <strong>{result}</strong>
              <button
                type="button"
                onClick={() => setResults({ ...results, [selected.id]: "" })}
                className="min-h-11 font-bold text-royal underline"
              >
                Undo
              </button>
            </div>
          ) : (
            <>
              <div className="flex flex-col gap-1.5">
                <label htmlFor="note" className="font-bold">
                  {note.label}
                </label>
                <textarea
                  id="note"
                  rows={3}
                  maxLength={500}
                  value={text}
                  onChange={(event) => {
                    setText(event.target.value);
                    setError(false);
                  }}
                  aria-invalid={error || undefined}
                  aria-describedby="note-help"
                  className="w-full rounded-md border-2 border-royal-field bg-white px-3 py-2.5"
                />
                <p id="note-help" role="alert" className="text-sm font-semibold text-link">
                  {error && note.missing}
                </p>
              </div>
              <div className="flex flex-wrap gap-2.5">
                {actions.map((action) => (
                  <button key={action.label} type="button" onClick={() => decide(action)} className={`btn flex-1 whitespace-nowrap ${looks[action.look]}`}>
                    {action.label}
                  </button>
                ))}
              </div>
            </>
          )}
        </section>
      </div>
    </>
  );
}

function PointMark({ ok }: { ok?: boolean }) {
  if (ok === undefined) return <span aria-hidden="true">•</span>;
  return (
    <svg viewBox="0 0 24 24" role="img" aria-label={ok ? "Yes" : "Problem"} className="size-6 shrink-0" fill="none" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="12" className={ok ? "fill-royal" : "fill-lotus"} />
      <path d={ok ? "M7 12.5l3.5 3.5L17 9" : "M12 6.5v6M12 16.8v.2"} className="stroke-white" />
    </svg>
  );
}
