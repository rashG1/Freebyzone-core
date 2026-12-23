export type FormErrors = { message: string; fields?: Record<string, string> };

const OFFLINE = "You seem to be offline. Check your connection and try again.";

export async function postAuth(path: string, body: unknown = {}): Promise<FormErrors | null> {
  try {
    const response = await fetch(`/api/auth/${path}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    if (response.ok) return null;
    return (await response.json()) as FormErrors;
  } catch {
    return { message: OFFLINE };
  }
}

export async function readMessage(response: Response) {
  const body = (await response.json().catch(() => null)) as { detail?: unknown; message?: unknown } | null;
  const text = body?.detail ?? body?.message;
  return typeof text === "string" ? text : "Something went wrong. Please try again.";
}
