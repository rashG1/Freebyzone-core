"use client";

import { useEffect, useState, type FormEvent } from "react";
import { Field } from "@/components/field";
import { FormMessage } from "@/components/form-message";
import { PasswordField } from "@/components/password-field";
import { postAuth, sendAuth, type FormErrors } from "@/lib/api-client";

const RESEND_SECONDS = 60;

export function JoinForm({ onSuccess }: { onSuccess: () => void }) {
  const [phone, setPhone] = useState("");
  const [codeSent, setCodeSent] = useState(false);
  const [wait, setWait] = useState(0);
  const [testMessage, setTestMessage] = useState<string>();
  const [errors, setErrors] = useState<FormErrors | null>(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (wait === 0) return;
    const timer = setTimeout(() => setWait(wait - 1), 1000);
    return () => clearTimeout(timer);
  }, [wait]);

  async function sendCode(event?: FormEvent) {
    event?.preventDefault();
    setBusy(true);
    const result = await sendAuth("register/code", { phone });
    setBusy(false);
    setErrors(result.error);
    if (result.error) return;
    setTestMessage(result.testMessage);
    setCodeSent(true);
    setWait(RESEND_SECONDS);
  }

  async function register(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    setBusy(true);
    const problem = await postAuth("register", {
      phone,
      code: data.get("code"),
      name: data.get("name"),
      password: data.get("password"),
    });
    setErrors(problem);
    if (problem) setBusy(false);
    else onSuccess();
  }

  const message = <FormMessage text={errors?.fields ? undefined : errors?.message} />;

  if (!codeSent) {
    return (
      <form key="phone" method="post" onSubmit={sendCode} className="flex flex-col gap-4">
        <p>One phone number, one fair chance. We&apos;ll send a 6-digit code by SMS.</p>
        {message}
        <Field
          id="phone"
          label="Phone number"
          type="tel"
          autoComplete="tel"
          placeholder="077 555 0123"
          required
          value={phone}
          onChange={(event) => setPhone(event.target.value)}
          error={errors?.fields?.phone}
        />
        <button type="submit" disabled={busy} className="btn bg-lotus text-lg text-white">
          {busy ? "Sending" : "Send me a code"}
        </button>
      </form>
    );
  }

  return (
    <form key="details" method="post" onSubmit={register} className="flex flex-col gap-4">
      {testMessage ? (
        <p role="status" className="rounded-md bg-ticket p-3">
          <strong>Test mode, no SMS was sent.</strong> {testMessage}
        </p>
      ) : (
        <p>We sent an SMS to {phone}. The code works for 5 minutes.</p>
      )}
      {message}
      <Field
        id="code"
        label="6-digit code"
        inputMode="numeric"
        autoComplete="one-time-code"
        maxLength={6}
        required
        error={errors?.fields?.code}
        className="text-2xl tracking-[0.3em]"
      />
      <Field id="name" label="Your name" autoComplete="name" maxLength={100} required error={errors?.fields?.name} />
      <input type="text" name="username" autoComplete="username" value={phone} readOnly hidden />
      <PasswordField
        id="password"
        label="Password"
        autoComplete="new-password"
        maxLength={128}
        required
        hint="At least 15 characters. A short sentence is easy to remember."
        error={errors?.fields?.password}
      />
      <button type="submit" disabled={busy} className="btn bg-lotus text-lg text-white">
        {busy ? "Creating your account" : "Create my account"}
      </button>
      <div className="flex flex-wrap justify-between gap-x-4">
        <button
          type="button"
          disabled={busy || wait > 0}
          onClick={() => sendCode()}
          className="min-h-11 font-semibold text-link"
        >
          {wait > 0 ? `New code in ${wait} s` : "Send a new code"}
        </button>
        <button
          type="button"
          onClick={() => {
            setCodeSent(false);
            setErrors(null);
          }}
          className="min-h-11 font-semibold text-link"
        >
          Use a different number
        </button>
      </div>
    </form>
  );
}
