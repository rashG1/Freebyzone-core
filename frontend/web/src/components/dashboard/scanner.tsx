"use client";

import { useState, type FormEvent } from "react";
import { QrCamera } from "@/components/dashboard/qr-camera";
import { FormMessage } from "@/components/form-message";
import { useAction } from "@/components/use-action";
import { scannedClaimType, type ScannedClaim } from "@/lib/api/types";
import { whenLabel } from "@/lib/dates";
import { cleanCode, conditionList, refusal } from "@/lib/offer-text";

type Step = { name: "ready" } | { name: "used"; title: string } | { name: "refused"; reason?: string } | { name: "found"; code: string; claim: ScannedClaim };

export function Scanner() {
  const { busy, problem, send, setProblem } = useAction();
  const [step, setStep] = useState<Step>({ name: "ready" });
  const [camera, setCamera] = useState(false);

  async function check(value: string) {
    setCamera(false);
    const code = cleanCode(value);
    if (!code) return setProblem("Type the code from the customer's phone.");
    const found = await send("POST", "redemptions/check", { code });
    if (!found) return setStep({ name: "refused" });
    const claim = scannedClaimType.parse(found);
    const reason = refusal(claim);
    setStep(reason ? { name: "refused", reason } : { name: "found", code, claim });
  }

  async function use(code: string) {
    const used = await send("POST", "redemptions", { code });
    setStep(used ? { name: "used", title: scannedClaimType.parse(used).title } : { name: "refused" });
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    void check(String(new FormData(event.currentTarget).get("code") ?? ""));
  }

  function next() {
    setProblem(undefined);
    setStep({ name: "ready" });
  }

  if (step.name === "used") {
    return (
      <div role="status" className="flex flex-col gap-4 rounded-xl bg-info p-5 text-white">
        <Mark ok />
        <h1 className="text-5xl">Done, give it</h1>
        <p className="wrap-anywhere">{step.title}. This code can&apos;t be used again.</p>
        <button type="button" onClick={next} className="btn bg-white text-lg text-ink">
          Scan the next one
        </button>
      </div>
    );
  }

  if (step.name === "found") {
    return (
      <div role="status" className="flex flex-col gap-4 rounded-xl bg-ticket p-5">
        <h1 className="text-5xl wrap-anywhere">{step.claim.title}</h1>
        <ul className="list-disc space-y-1 pl-5 wrap-anywhere">
          {conditionList(step.claim.conditions).map((condition) => (
            <li key={condition}>{condition}</li>
          ))}
        </ul>
        <p>This code works until {whenLabel(step.claim.useUntil)}.</p>
        <button type="button" disabled={busy} onClick={() => use(step.code)} className="btn bg-ink text-lg text-white">
          {busy ? "Saving" : "Mark as used"}
        </button>
        <button type="button" disabled={busy} onClick={next} className="min-h-11 font-semibold underline">
          Cancel, don&apos;t use it yet
        </button>
      </div>
    );
  }

  if (step.name === "refused") {
    return (
      <div role="alert" className="flex flex-col gap-4 rounded-xl bg-tint p-5">
        <Mark />
        <h1 className="text-5xl">Don&apos;t give it</h1>
        <p>{step.reason ?? problem}</p>
        <button type="button" onClick={next} className="btn bg-ink text-lg text-white">
          Scan another code
        </button>
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-5">
      <h1 className="text-5xl">Scan a QR code</h1>
      <p>Point the camera at the QR code on the customer&apos;s phone.</p>
      {camera && (
        <QrCamera
          onCode={check}
          onProblem={(message) => {
            setCamera(false);
            setProblem(message);
          }}
        />
      )}
      <button
        type="button"
        disabled={busy}
        onClick={() => {
          setProblem(undefined);
          setCamera(!camera);
        }}
        className="btn bg-ticket text-lg text-ink"
      >
        {camera ? "Close the camera" : "Open the camera"}
      </button>
      <FormMessage text={problem} />
      <form onSubmit={submit} className="flex flex-col gap-1.5">
        <label htmlFor="code" className="font-semibold">
          Or type the code
        </label>
        <div className="flex gap-2">
          <input
            id="code"
            name="code"
            maxLength={64}
            autoComplete="off"
            autoCapitalize="characters"
            spellCheck={false}
            placeholder="K7M4 QX2P"
            className="h-12 min-w-0 flex-1 rounded-md border-2 border-field px-3.5 tracking-widest uppercase"
          />
          <button type="submit" disabled={busy} className="btn bg-ink text-white">
            {busy ? "Checking" : "Check"}
          </button>
        </div>
      </form>
    </div>
  );
}

function Mark({ ok = false }: { ok?: boolean }) {
  return (
    <svg viewBox="0 0 64 64" aria-hidden="true" className="size-16" fill="none" strokeWidth="7" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="32" cy="32" r="32" className={ok ? "fill-white" : "fill-lotus"} />
      <path d={ok ? "M18 33l10 10 19-21" : "M21 21l22 22M43 21L21 43"} className={ok ? "stroke-info" : "stroke-white"} />
    </svg>
  );
}
