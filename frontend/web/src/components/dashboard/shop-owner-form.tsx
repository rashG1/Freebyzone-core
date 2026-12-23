"use client";

import { useState, type FormEvent } from "react";
import { Field } from "@/components/field";
import { FormMessage } from "@/components/form-message";
import { useSession } from "@/components/session-provider";
import { readMessage } from "@/lib/api-client";
import { sendCodeSchema } from "@/lib/auth-schemas";

type Owner = { id: string; name: string; phone: string };

const PATH = "auth/admin/shop-owners";
const OFFLINE = "You seem to be offline. Check your connection and try again.";

export function ShopOwnerForm() {
  const { apiFetch } = useSession();
  const [busy, setBusy] = useState(false);
  const [phoneError, setPhoneError] = useState<string>();
  const [problem, setProblem] = useState<string>();
  const [owner, setOwner] = useState<Owner | null>(null);
  const [removed, setRemoved] = useState("");

  async function send(path: string, init: RequestInit) {
    setBusy(true);
    setProblem(undefined);
    const response = await apiFetch(path, init).catch(() => null);
    setBusy(false);
    if (response?.ok) return (await response.json()) as Owner;
    setProblem(response ? (response.status === 401 ? "Please log in again." : await readMessage(response)) : OFFLINE);
    return null;
  }

  async function add(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const parsed = sendCodeSchema.safeParse({ phone: String(new FormData(form).get("phone") ?? "") });
    setPhoneError(parsed.error?.issues[0]?.message);
    if (!parsed.success) return;
    setOwner(null);
    setRemoved("");
    const added = await send(PATH, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(parsed.data),
    });
    if (!added) return;
    setOwner(added);
    form.reset();
  }

  async function remove(target: Owner) {
    if (!(await send(`${PATH}/${target.id}`, { method: "DELETE" }))) return;
    setOwner(null);
    setRemoved(target.name);
  }

  return (
    <div className="flex max-w-md flex-col gap-5">
      <form noValidate onSubmit={add} className="flex flex-col gap-4">
        <FormMessage text={problem} />
        <Field id="phone" label="Their phone number" type="tel" autoComplete="off" placeholder="077 555 0123" error={phoneError} />
        <button type="submit" disabled={busy} className="btn bg-royal text-lg text-white">
          Make shop owner
        </button>
      </form>
      <div role="status">
        {owner && (
          <div className="flex flex-col gap-2 rounded-xl bg-royal-tint p-5">
            <strong>{owner.name} is now a shop owner</strong>
            <p>{owner.phone}. They should log out and log in again.</p>
            <button type="button" disabled={busy} onClick={() => remove(owner)} className="min-h-11 self-start font-bold text-royal underline">
              Undo
            </button>
          </div>
        )}
        {removed && <p className="rounded-xl bg-royal-tint p-5">{removed} is no longer a shop owner.</p>}
      </div>
    </div>
  );
}
