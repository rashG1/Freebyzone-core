"use client";

import { useState, type FormEvent } from "react";
import { Field } from "@/components/field";
import { FormMessage } from "@/components/form-message";
import { PasswordField } from "@/components/password-field";
import { sendAuth, type FormErrors } from "@/lib/api-client";

export function LoginForm({ onSuccess }: { onSuccess: (home: string) => void }) {
  const [errors, setErrors] = useState<FormErrors | null>(null);
  const [busy, setBusy] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    setBusy(true);
    const { error, home } = await sendAuth("login", { phone: data.get("phone"), password: data.get("password") });
    setErrors(error);
    if (error) setBusy(false);
    else onSuccess(home ?? "/");
  }

  return (
    <form method="post" onSubmit={submit} className="flex flex-col gap-4">
      <FormMessage text={errors?.fields ? undefined : errors?.message} />
      <Field
        id="phone"
        label="Phone number"
        type="tel"
        autoComplete="username"
        placeholder="077 555 0123"
        required
        error={errors?.fields?.phone}
      />
      <PasswordField
        id="password"
        label="Password"
        autoComplete="current-password"
        required
        error={errors?.fields?.password}
      />
      <button type="submit" disabled={busy} className="btn bg-lotus text-lg text-white">
        {busy ? "Logging in" : "Log in"}
      </button>
    </form>
  );
}
