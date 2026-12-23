import type { ReactNode } from "react";

type NoticeProps = { title: string; tone?: "info" | "problem" | "good"; children?: ReactNode };

const tones = { info: "bg-info-tint", problem: "bg-tint", good: "bg-ticket" };

export function Notice({ title, tone = "info", children }: NoticeProps) {
  return (
    <div role="status" className={`flex max-w-3xl flex-col gap-2 rounded-xl p-5 ${tones[tone]}`}>
      <p className="font-display text-3xl font-bold leading-none">{title}</p>
      {children}
    </div>
  );
}
