"use client";

import { useRouter } from "next/navigation";
import { createContext, useCallback, useContext, useEffect, useRef, useState, type ReactNode } from "react";
import { LoginForm } from "@/components/login-form";
import type { Area } from "@/lib/roles";

type Session = {
  signedIn: boolean;
  areas: Area[];
  requestLogin: () => Promise<boolean>;
  apiFetch: (path: string, init?: RequestInit) => Promise<Response>;
};

const CHECK_EVERY_MS = 60_000;
const SessionContext = createContext<Session | null>(null);

export function useSession() {
  const session = useContext(SessionContext);
  if (!session) throw new Error("useSession needs SessionProvider");
  return session;
}

type SessionProviderProps = { active: boolean; areas: Area[]; children: ReactNode };

export function SessionProvider({ active, areas, children }: SessionProviderProps) {
  const router = useRouter();
  const dialog = useRef<HTMLDialogElement>(null);
  const waiting = useRef<((loggedIn: boolean) => void)[]>([]);
  const lastCheck = useRef(0);
  const [ended, setEnded] = useState(false);
  const [open, setOpen] = useState(false);
  const signedIn = active && !ended;

  const requestLogin = useCallback(() => {
    setEnded(true);
    setOpen(true);
    if (!dialog.current?.open) dialog.current?.showModal();
    return new Promise<boolean>((resolve) => waiting.current.push(resolve));
  }, []);

  const finish = useCallback(
    (loggedIn: boolean) => {
      if (loggedIn) setEnded(false);
      for (const resolve of waiting.current.splice(0)) resolve(loggedIn);
      dialog.current?.close();
      router.refresh();
    },
    [router],
  );

  const apiFetch = useCallback(
    async (path: string, init?: RequestInit) => {
      const send = () => fetch(`/api/gateway/${path}`, init);
      const response = await send();
      if (response.status !== 401) return response;
      return (await requestLogin()) ? send() : response;
    },
    [requestLogin],
  );

  useEffect(() => {
    if (!signedIn) return;
    lastCheck.current = Date.now();

    async function check() {
      if (document.visibilityState !== "visible" || Date.now() - lastCheck.current < CHECK_EVERY_MS) return;
      lastCheck.current = Date.now();
      const response = await fetch("/api/auth/session").catch(() => null);
      if (!response?.ok) return;
      const { status } = (await response.json()) as { status: string };
      if (status === "guest" || status === "ended") void requestLogin();
    }

    document.addEventListener("visibilitychange", check);
    return () => document.removeEventListener("visibilitychange", check);
  }, [signedIn, requestLogin]);

  return (
    <SessionContext value={{ signedIn, areas, requestLogin, apiFetch }}>
      {children}
      <dialog
        ref={dialog}
        aria-labelledby="login-again"
        onClose={() => {
          setOpen(false);
          if (waiting.current.length > 0) finish(false);
        }}
        className="m-auto w-[min(100%-2rem,28rem)] rounded-xl p-5 text-ink backdrop:bg-ink/70"
      >
        {open && (
          <div className="flex flex-col gap-4">
            <h2 id="login-again" className="text-4xl">
              Please log in again
            </h2>
            <p>Your login has ended. Log in and carry on from this page.</p>
            <LoginForm onSuccess={() => finish(true)} />
            <button type="button" onClick={() => finish(false)} className="min-h-11 font-semibold text-link">
              Continue without logging in
            </button>
          </div>
        )}
      </dialog>
    </SessionContext>
  );
}
