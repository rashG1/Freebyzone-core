"use client";

import Link from "next/link";
import { useState, type FormEvent } from "react";
import { Field } from "@/components/field";
import { FormMessage } from "@/components/form-message";
import { OfferArt } from "@/components/offer-art";
import { localDateTime } from "@/lib/dates";
import { offerSchema } from "@/lib/offer-form";
import type { OfferArt as Art, OfferKind } from "@/lib/offers";

const kinds: { id: OfferKind; label: string; text: string }[] = [
  { id: "instant", label: "Claim now", text: "Limited stock. First to claim gets it." },
  { id: "draw", label: "Draw", text: "Few prizes, many people. Winners are random." },
  { id: "open", label: "Open to everyone", text: "No stock limit, such as 20% off." },
];

const pictures: { id: Art; label: string }[] = [
  { id: "coffee", label: "Coffee" },
  { id: "kottu", label: "Food" },
  { id: "phones", label: "Phones" },
  { id: "haircut", label: "Salon" },
];

type OfferFormProps = { shopName: string; opens: string; closes: string };

export function OfferForm({ shopName, opens, closes }: OfferFormProps) {
  const [kind, setKind] = useState<OfferKind>("instant");
  const [art, setArt] = useState<Art>("coffee");
  const [title, setTitle] = useState("");
  const [stock, setStock] = useState("20");
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [checked, setChecked] = useState(false);

  const amount = Number(stock) > 0 ? Number(stock).toLocaleString("en-US") : "0";
  const line = { instant: `${amount} available`, draw: `${amount} prizes, free to enter`, open: "Open to everyone" }[kind];

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    const parsed = offerSchema(localDateTime()).safeParse({
      ...Object.fromEntries(data),
      stock: data.get("stock") || undefined,
      weekly: data.has("weekly"),
    });
    const problems: Record<string, string> = {};
    for (const issue of parsed.error?.issues ?? []) problems[String(issue.path[0])] ??= issue.message;
    setErrors(problems);
    setChecked(parsed.success);
  }

  return (
    <form noValidate onSubmit={submit} onChange={() => setChecked(false)} className="flex flex-col gap-8 lg:flex-row lg:items-start">
      <div className="flex min-w-0 flex-col gap-6 lg:flex-3">
        <fieldset className="flex flex-col gap-2.5">
          <legend className="mb-2.5 font-bold">How do people get it?</legend>
          <div className="grid gap-2.5 sm:grid-cols-3">
            {kinds.map(({ id, label, text }) => (
              <label
                key={id}
                className="flex cursor-pointer flex-col gap-1 rounded-lg border-2 border-field p-3.5 has-checked:border-ink has-checked:bg-ticket has-focus-visible:outline-3 has-focus-visible:outline-info"
              >
                <input type="radio" name="kind" value={id} checked={kind === id} onChange={() => setKind(id)} className="sr-only" />
                <strong>{label}</strong>
                <span className="text-sm">{text}</span>
              </label>
            ))}
          </div>
        </fieldset>
        <Field
          id="title"
          label="Offer title"
          maxLength={40}
          placeholder="Free slice of cake"
          value={title}
          onChange={(event) => setTitle(event.target.value)}
          error={errors.title}
        />
        <div className="grid gap-4 sm:grid-cols-2">
          {kind !== "open" && (
            <Field
              id="stock"
              label={kind === "draw" ? "Number of prizes" : "How many"}
              type="number"
              min={1}
              value={stock}
              onChange={(event) => setStock(event.target.value)}
              error={errors.stock}
            />
          )}
          <div className="flex flex-col gap-1.5">
            <label htmlFor="art" className="font-semibold">
              Picture
            </label>
            <select id="art" name="art" value={art} onChange={(event) => setArt(event.target.value as Art)} className="h-12 w-full rounded-md border-2 border-field bg-white px-3">
              {pictures.map(({ id, label }) => (
                <option key={id} value={id}>
                  {label}
                </option>
              ))}
            </select>
          </div>
          <Field id="opens" label="Opens" type="datetime-local" defaultValue={opens} error={errors.opens} />
          <Field id="closes" label="Closes" type="datetime-local" defaultValue={closes} error={errors.closes} />
        </div>
        <div className="flex flex-col gap-1.5">
          <label htmlFor="conditions" className="font-semibold">
            Conditions people must know first
          </label>
          <textarea
            id="conditions"
            name="conditions"
            rows={3}
            maxLength={300}
            defaultValue="One for each person. No purchase needed."
            aria-invalid={errors.conditions ? true : undefined}
            aria-describedby={errors.conditions ? "conditions-help" : undefined}
            className="w-full rounded-md border-2 border-field px-3.5 py-3"
          />
          {errors.conditions && (
            <p id="conditions-help" className="text-sm font-semibold text-link">
              {errors.conditions}
            </p>
          )}
        </div>
        <label className="flex min-h-11 items-center gap-3">
          <input type="checkbox" name="weekly" className="size-5 shrink-0 accent-lotus" />
          <span>
            <strong>Repeat every week</strong> as Quiet Hours
          </span>
        </label>
      </div>
      <div className="flex min-w-0 flex-col gap-4 lg:flex-2">
        <h2 className="font-sans text-base">What customers will see</h2>
        <div className="overflow-hidden rounded-xl bg-tint">
          <OfferArt art={art} className="aspect-[2/1] w-full" />
          <div className="flex flex-col gap-1 p-4">
            <p className="text-sm text-muted">{shopName}</p>
            <p className="font-display text-3xl font-bold leading-none wrap-anywhere">{title || "Offer title"}</p>
            <p className="pt-2 font-bold text-link">{line}</p>
          </div>
        </div>
        <p className="rounded-xl bg-tint p-4 text-[15px]">
          After it goes live, you can add stock or time, but you can&apos;t reduce them or change how people get it.
        </p>
        <FormMessage text={Object.keys(errors).length > 0 ? "Please check the marked fields." : undefined} />
        <button type="submit" className="btn bg-lotus text-lg text-white">
          Schedule offer
        </button>
        <div role="status">
          {checked && (
            <div className="flex flex-col gap-1 rounded-xl bg-info-tint p-4">
              <strong>Your offer is ready</strong>
              <p className="text-[15px]">It isn&apos;t published, because saving offers is not available yet.</p>
              <Link href="/shop" className="py-2 font-bold text-link">
                Back to today
              </Link>
            </div>
          )}
        </div>
      </div>
    </form>
  );
}
