"use client";

import { useState, type ComponentProps } from "react";
import { Field } from "@/components/field";

export function PasswordField(props: Omit<ComponentProps<typeof Field>, "type">) {
  const [visible, setVisible] = useState(false);
  return (
    <div className="flex flex-col items-start">
      <div className="w-full">
        <Field {...props} type={visible ? "text" : "password"} autoCapitalize="none" spellCheck={false} />
      </div>
      <button
        type="button"
        aria-pressed={visible}
        onClick={() => setVisible(!visible)}
        className="min-h-11 text-sm font-semibold text-link"
      >
        {visible ? "Hide password" : "Show password"}
      </button>
    </div>
  );
}
