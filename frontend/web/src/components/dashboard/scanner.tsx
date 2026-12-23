"use client";

import { useState, type FormEvent } from "react";
import { FormMessage } from "@/components/form-message";
import { QrCamera } from "@/components/dashboard/qr-camera";
import { checkClaim, cleanCode, sampleCodes, type ClaimResult } from "@/lib/sample/claims";

type Step = { name: "ready" } | { name: "used" } | { name: "result"; code: string; claim: ClaimResult };

export function Scanner() {
  const [step, setStep] = useState<Step>({ name: "ready" });
  const [camera, setCamera] = useState(false);
  const [problem, setProblem] = useState<string>();
  const [used, setUsed] = useState<ReadonlySet<string>>(new Set());

  function check(code: string) {
    setCamera(false);
    setProblem(undefined);
    setStep({ name: "result", code: cleanCode(code), claim: checkClaim(code, used) });
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const code = String(new FormData(event.currentTarget).get("code") ?? "");
    if (cleanCode(code)) check(code);
    else setProblem("Type the code from the customer's phone.");
  }

  const next = () => setStep({ name: "ready" });

  if (step.name === "used") {
    return (
      <div role="status" className="flex flex-col gap-4 rounded-xl bg-info p-5 text-white">
        <Mark ok />
        <h1 className="text-5xl">Done, enjoy it</h1>
        <p>This QR code can&apos;t be used again.</p>
        <button type="button" onClick={next} className="btn bg-white text-lg text-ink">
          Scan the next one
        </button>
      </div>
    );
  }

  if (step.name === "result" && step.claim.status === "valid") {
    return (
      <div role="status" className="flex flex-col gap-4 rounded-xl bg-ticket p-5">
        <h1 className="text-5xl">{step.claim.title}</h1>
        <p>{step.claim.detail}</p>
        <button
          type="button"
          onClick={() => {
            setUsed(new Set([...used, step.code]));
            setStep({ name: "used" });
          }}
          className="btn bg-ink text-lg text-white"
        >
          Mark as used
        </button>
        <button type="button" onClick={next} className="min-h-11 font-semibold underline">
          Cancel, don&apos;t use it yet
        </button>
      </div>
    );
  }

  if (step.name === "result") {
    return (
      <div role="alert" className="flex flex-col gap-4 rounded-xl bg-tint p-5">
        <Mark />
        <h1 className="text-5xl">{step.claim.title}</h1>
        <p>{step.claim.detail}</p>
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
            placeholder="K7M 4QX"
            className="h-12 min-w-0 flex-1 rounded-md border-2 border-field px-3.5 tracking-widest uppercase"
          />
          <button type="submit" className="btn bg-ink text-white">
            Check
          </button>
        </div>
      </form>
      <p className="text-[15px] text-muted">Sample codes to try: {sampleCodes.join(", ")}</p>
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
