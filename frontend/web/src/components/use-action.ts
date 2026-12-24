"use client";

import { useState } from "react";
import { useSession } from "@/components/session-provider";
import { OFFLINE, readMessage } from "@/lib/api-client";

type Method = "POST" | "PUT" | "DELETE";

const BUSY = 503;
const FIRST_WAIT_MS = 1000;

export function useAction() {
  const { apiFetch } = useSession();
  const [busy, setBusy] = useState(false);
  const [problem, setProblem] = useState<string>();

  async function send(method: Method, path: string, body?: object, tries = 1): Promise<unknown> {
    setBusy(true);
    setProblem(undefined);
    const file = body instanceof FormData;
    const init = {
      method,
      headers: body && !file ? { "Content-Type": "application/json" } : undefined,
      body: file ? body : body && JSON.stringify(body),
    };
    let response = await apiFetch(path, init).catch(() => null);
    for (let tried = 1; tried < tries && response?.status === BUSY; tried += 1) {
      await pause(FIRST_WAIT_MS * (tried + Math.random()));
      response = await apiFetch(path, init).catch(() => null);
    }
    setBusy(false);
    if (response?.ok) return response.status === 204 ? true : response.json();
    if (!response) setProblem(OFFLINE);
    else setProblem(response.status === 401 ? "Please log in again." : await readMessage(response));
    return null;
  }

  return { busy, problem, send, setProblem };
}

const pause = (ms: number) => new Promise((done) => setTimeout(done, ms));
