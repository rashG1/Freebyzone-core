import type { ComponentProps } from "react";

type TextAreaProps = ComponentProps<"textarea"> & { id: string; label: string; hint?: string; error?: string };

export function TextArea({ id, label, hint, error, ...area }: TextAreaProps) {
  const help = error ?? hint;
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className="font-semibold">
        {label}
      </label>
      <textarea
        id={id}
        name={id}
        rows={3}
        aria-invalid={error ? true : undefined}
        aria-describedby={help ? `${id}-help` : undefined}
        className={`w-full rounded-md border-2 bg-white px-3.5 py-3 ${error ? "border-link" : "border-field"}`}
        {...area}
      />
      {help && (
        <p id={`${id}-help`} className={`text-sm ${error ? "font-semibold text-link" : "text-muted"}`}>
          {help}
        </p>
      )}
    </div>
  );
}
