import type { ComponentProps } from "react";

type FieldProps = ComponentProps<"input"> & { id: string; label: string; hint?: string; error?: string };

export function Field({ id, label, hint, error, className = "", ...input }: FieldProps) {
  const help = error ?? hint;
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className="font-semibold">
        {label}
      </label>
      <input
        id={id}
        name={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={help ? `${id}-help` : undefined}
        className={`h-12 w-full rounded-md border-2 bg-white px-3.5 ${error ? "border-link" : "border-field"} ${className}`}
        {...input}
      />
      {help && (
        <p id={`${id}-help`} className={`text-sm ${error ? "font-semibold text-link" : "text-muted"}`}>
          {help}
        </p>
      )}
    </div>
  );
}
