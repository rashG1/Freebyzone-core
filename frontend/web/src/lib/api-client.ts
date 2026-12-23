export type FormErrors = { message: string; fields?: Record<string, string> };
export type AuthResult = { error: FormErrors | null; testMessage?: string };

const OFFLINE = "You seem to be offline. Check your connection and try again.";

export async function sendAuth(path: string, body: unknown = {}): Promise<AuthResult> {
  try {
    const response = await fetch(`/api/auth/${path}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    const data = (await response.json()) as FormErrors & { testMessage?: string };
    return response.ok ? { error: null, testMessage: data.testMessage } : { error: data };
  } catch {
    return { error: { message: OFFLINE } };
  }
}

export async function postAuth(path: string, body?: unknown) {
  return (await sendAuth(path, body)).error;
}

export async function readMessage(response: Response) {
  const body = (await response.json().catch(() => null)) as { detail?: unknown; message?: unknown } | null;
  const text = body?.detail ?? body?.message;
  return typeof text === "string" ? text : "Something went wrong. Please try again.";
}
