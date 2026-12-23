import type { ComponentProps } from "react";

type SelectProps = ComponentProps<"select"> & { id: string; label: string; options: { value: string; label: string }[] };

export function Select({ id, label, options, ...select }: SelectProps) {
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className="font-semibold">
        {label}
      </label>
      <select id={id} name={id} className="h-12 w-full rounded-md border-2 border-field bg-white px-3" {...select}>
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </div>
  );
}
