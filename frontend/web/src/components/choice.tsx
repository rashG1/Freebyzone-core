import type { ComponentProps, ReactNode } from "react";

type ChoiceProps = Omit<ComponentProps<"input">, "type"> & { title: string; children?: ReactNode };

export function Choice({ title, children, ...input }: ChoiceProps) {
  return (
    <label
      className={`flex flex-col gap-1 rounded-lg border-2 border-field p-3.5 has-checked:border-ink has-checked:bg-ticket has-focus-visible:outline-3 has-focus-visible:outline-info ${input.disabled ? "opacity-60" : "cursor-pointer"}`}
    >
      <input type="radio" className="sr-only" {...input} />
      <strong className="wrap-anywhere">{title}</strong>
      {children}
    </label>
  );
}
