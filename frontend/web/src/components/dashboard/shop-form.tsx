"use client";

import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import { Field } from "@/components/field";
import { FormMessage } from "@/components/form-message";
import { TextArea } from "@/components/text-area";
import { useAction } from "@/components/use-action";
import type { Shop } from "@/lib/api/types";
import { problemsOf, type Problems } from "@/lib/form-problems";
import { shopSchema } from "@/lib/shop-form";

type ShopFormProps = { shop: Shop | null; submit: string; phone?: string };

export function ShopForm({ shop, submit, phone }: ShopFormProps) {
  const router = useRouter();
  const { busy, problem, send } = useAction();
  const [problems, setProblems] = useState<Problems>({});
  const [saved, setSaved] = useState(false);

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSaved(false);
    const parsed = shopSchema.safeParse(Object.fromEntries(new FormData(event.currentTarget)));
    setProblems(problemsOf(parsed.error));
    if (!parsed.success) return;
    if (!(await send(shop ? "PUT" : "POST", shop ? "shops/mine" : "shops", parsed.data))) return;
    setSaved(true);
    router.refresh();
  }

  return (
    <form noValidate onSubmit={save} onChange={() => setSaved(false)} className="flex max-w-xl flex-col gap-4">
      <Field
        id="name"
        label="Shop name"
        maxLength={60}
        autoComplete="organization"
        placeholder="Lake Road Café"
        defaultValue={shop?.name}
        readOnly={shop?.status === "APPROVED"}
        hint={shop?.status === "APPROVED" ? "An admin checked this name, so it can't be changed here." : undefined}
        error={problems.name}
      />
      <TextArea id="about" label="What do you sell?" maxLength={300} placeholder="Coffee and short eats by the lake. Open 7 AM to 9 PM every day." defaultValue={shop?.about} error={problems.about} />
      <Field id="place" label="Address" maxLength={120} autoComplete="street-address" placeholder="12 Lake Road, Kandy" defaultValue={shop?.place} error={problems.place} />
      <Field id="phone" label="Shop phone number" type="tel" autoComplete="tel" placeholder="077 555 0123" defaultValue={shop?.phone ?? phone} hint="Customers see this number." error={problems.phone} />
      <FormMessage text={problem} />
      <button type="submit" disabled={busy} className="btn bg-lotus text-lg text-white">
        {busy ? "Saving" : submit}
      </button>
      <p role="status" className="font-semibold text-info">
        {saved && "Saved."}
      </p>
    </form>
  );
}
