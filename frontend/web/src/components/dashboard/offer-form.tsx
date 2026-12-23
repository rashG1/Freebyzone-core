"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import { Choice } from "@/components/choice";
import { Field } from "@/components/field";
import { FormMessage } from "@/components/form-message";
import { OfferPicture } from "@/components/offer-picture";
import { Photo } from "@/components/photo";
import { Select } from "@/components/select";
import { TextArea } from "@/components/text-area";
import { useAction } from "@/components/use-action";
import { categories, offerKinds, type Category, type OfferKind, type Place } from "@/lib/api/types";
import { localDateTime } from "@/lib/dates";
import { problemsOf, type Problems } from "@/lib/form-problems";
import { categoryNames, kindNames } from "@/lib/looks";
import { offerSchema, type OfferDraft } from "@/lib/offer-form";
import { amount, availability } from "@/lib/offer-text";

type OfferFormProps = { places: Place[]; draft: OfferDraft; shopName: string; offerId?: string; live?: boolean };

const categoryOptions = categories.map((value) => ({ value, label: categoryNames[value] }));

export function OfferForm({ places, draft, shopName, offerId, live = false }: OfferFormProps) {
  const router = useRouter();
  const { busy, problem, send } = useAction();
  const [problems, setProblems] = useState<Problems>({});
  const [roomId, setRoomId] = useState(draft.roomId);
  const [kind, setKind] = useState<OfferKind>(draft.kind);
  const [category, setCategory] = useState<Category>(draft.category);
  const [title, setTitle] = useState(draft.title);
  const [stock, setStock] = useState(draft.stock);
  const [imageId, setImageId] = useState(draft.imageId);
  const [openNow, setOpenNow] = useState(draft.opens === "");

  const place = places.find((item) => (item.roomId ?? "") === roomId) ?? places[0];
  const plan = place?.plan;
  const items = Math.max(0, Math.floor(Number(stock)) || 0);

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const parsed = offerSchema(localDateTime()).safeParse(Object.fromEntries(new FormData(event.currentTarget)));
    setProblems(problemsOf(parsed.error));
    if (!parsed.success) return;
    const saved = offerId
      ? await send("PUT", `offers/${offerId}`, parsed.data)
      : await send("POST", "offers", { roomId: roomId || null, offer: parsed.data });
    if (!saved) return;
    router.push("/shop");
    router.refresh();
  }

  function choosePlace(id: string) {
    setRoomId(id);
    setImageId("");
  }

  return (
    <form noValidate onSubmit={save} className="flex flex-col gap-8 lg:flex-row lg:items-start">
      <div className="flex min-w-0 flex-col gap-6 lg:flex-3">
        {!offerId && (
          <fieldset className="flex flex-col gap-2.5">
            <legend className="mb-2.5 font-bold">Where do you want to publish it?</legend>
            <div className="grid gap-2.5 sm:grid-cols-2">
              {places.map((item) => {
                const full = item.liveOffers >= item.plan.liveOffers;
                return (
                  <Choice key={item.roomId ?? "common"} name="place" title={item.name} checked={(item.roomId ?? "") === roomId} disabled={full} onChange={() => choosePlace(item.roomId ?? "")}>
                    <span className="text-sm">
                      {item.plan.name} plan, {amount(item.liveOffers)} of {amount(item.plan.liveOffers)} live offers used
                    </span>
                    {full && <span className="text-sm font-semibold text-link">Full. Wait until one closes, or remove one.</span>}
                  </Choice>
                );
              })}
            </div>
            {places.length === 1 && (
              <p className="text-sm text-muted">
                Want more offers, pictures and your own page?{" "}
                <Link href="/shop/rooms" className="font-semibold text-link underline">
                  Ask for a room
                </Link>
              </p>
            )}
          </fieldset>
        )}
        {live ? (
          <Fixed draft={draft} />
        ) : (
          <>
            <fieldset className="flex flex-col gap-2.5">
              <legend className="mb-2.5 font-bold">How do people get it?</legend>
              <div className="grid gap-2.5 sm:grid-cols-3">
                {offerKinds.map((id) => (
                  <Choice key={id} name="kind" value={id} title={kindNames[id].name} checked={kind === id} onChange={() => setKind(id)}>
                    <span className="text-sm">{kindNames[id].text}</span>
                  </Choice>
                ))}
              </div>
            </fieldset>
            {kind === "INSTANT" && (
              <label className="flex items-start gap-3">
                <input type="checkbox" name="keepOrder" value="yes" defaultChecked={draft.keepOrder} className="mt-1 size-5 shrink-0 accent-lotus" />
                <span>
                  <strong>Keep the exact order.</strong> The first to tap is always first, even when thousands tap together. Answers can take a little longer.
                </span>
              </label>
            )}
            <Field id="title" label="Offer title" maxLength={60} placeholder="Free slice of cake" value={title} onChange={(event) => setTitle(event.target.value)} error={problems.title} />
            <TextArea id="about" label="What do people get?" rows={2} maxLength={160} placeholder="Any hot coffee, one cup for each person." defaultValue={draft.about} error={problems.about} />
            <TextArea id="conditions" label="Conditions people must know first" maxLength={300} defaultValue={draft.conditions} hint="Write one sentence for each condition." error={problems.conditions} />
          </>
        )}
        <div className="grid gap-4 sm:grid-cols-2">
          {kind !== "OPEN" && (
            <Field
              id="stock"
              label={kind === "DRAW" ? "Number of prizes" : "How many items"}
              type="number"
              inputMode="numeric"
              min={live ? draft.stock : 1}
              max={plan?.itemsPerOffer}
              value={stock}
              onChange={(event) => setStock(event.target.value)}
              hint={plan && `Up to ${amount(plan.itemsPerOffer)} in the ${plan.name} plan.`}
              error={problems.stock}
            />
          )}
          <Select id="category" label="Kind of offer" value={category} options={categoryOptions} onChange={(event) => setCategory(event.target.value as Category)} />
        </div>
        <fieldset className="grid gap-4 sm:grid-cols-2">
          <legend className="mb-2.5 font-bold">When?</legend>
          {live ? (
            <input type="hidden" name="opens" value={draft.opens} />
          ) : (
            <>
              <label className="flex min-h-11 items-center gap-3 sm:col-span-2">
                <input type="checkbox" checked={openNow} onChange={(event) => setOpenNow(event.target.checked)} className="size-5 shrink-0 accent-lotus" />
                Open it as soon as I publish
              </label>
              {!openNow && <Field id="opens" label="Opens" type="datetime-local" defaultValue={draft.opens || draft.closes} error={problems.opens} />}
            </>
          )}
          <Field
            id="closes"
            label="Closes"
            type="datetime-local"
            min={live ? draft.closes : undefined}
            defaultValue={draft.closes}
            hint={plan && `Up to ${plan.daysPerOffer} days after it opens.`}
            error={problems.closes}
          />
          {kind === "DRAW" && <Field id="results" label="Results" type="datetime-local" min={live ? draft.results : undefined} defaultValue={draft.results} hint="Winners are picked at this time." error={problems.results} />}
          <Field
            id="useUntil"
            label="People can use it until"
            type="datetime-local"
            min={live ? draft.useUntil : undefined}
            defaultValue={draft.useUntil}
            hint={kind === "DRAW" ? "Give winners a day to confirm, and time to visit." : undefined}
            error={problems.useUntil}
          />
        </fieldset>
        {place && place.images.length > 0 && (
          <fieldset className="flex flex-col gap-2.5">
            <legend className="mb-2.5 font-bold">Picture</legend>
            <div className="grid grid-cols-2 gap-2.5 sm:grid-cols-4">
              <Choice name="imageId" value="" title="Drawing" checked={imageId === ""} onChange={() => setImageId("")} />
              {place.images.map((id, index) => (
                <Choice key={id} name="imageId" value={id} title={`Picture ${index + 1}`} checked={imageId === id} onChange={() => setImageId(id)}>
                  <Photo id={id} alt="" sizes="180px" className="aspect-[2/1] w-full rounded-md" />
                </Choice>
              ))}
            </div>
          </fieldset>
        )}
        {place?.roomId && place.plan.pinnedOffers > 0 && (
          <Select
            id="pin"
            label="Put it at the top of your room"
            defaultValue={draft.pin}
            options={[
              { value: "", label: "No, show it in the normal order" },
              ...Array.from({ length: place.plan.pinnedOffers }, (_, index) => ({ value: String(index + 1), label: `Place ${index + 1}` })),
            ]}
          />
        )}
      </div>
      <div className="flex min-w-0 flex-col gap-4 lg:sticky lg:top-4 lg:flex-2">
        <h2 className="font-sans text-base">What customers will see</h2>
        <div className="overflow-hidden rounded-xl bg-tint">
          <OfferPicture offer={{ imageId: imageId || null, category, title: title || "Your offer" }} sizes="(min-width: 1024px) 400px, 100vw" className="aspect-[2/1] w-full" />
          <div className="flex flex-col gap-1 p-4">
            <p className="text-sm text-muted">{place?.roomId ? place.name : shopName}</p>
            <p className="font-display text-3xl font-bold leading-none wrap-anywhere">{title || "Offer title"}</p>
            <p className="pt-2 font-bold text-link">{availability({ kind, state: "UPCOMING", stock: items, remaining: items, entries: 0 })}</p>
          </div>
        </div>
        <p className="rounded-xl bg-tint p-4 text-[15px]">
          {live
            ? "This offer is live. You can add items and time, or change its picture. You can't make it smaller or change what you promised."
            : "After it opens, you can add items or time, but you can't take them away or change what you promised."}
        </p>
        <FormMessage text={Object.keys(problems).length > 0 ? "Please check the marked fields." : problem} />
        <button type="submit" disabled={busy} className="btn bg-lotus text-lg text-white">
          {busy ? "Saving" : offerId ? "Save changes" : "Publish offer"}
        </button>
      </div>
    </form>
  );
}

function Fixed({ draft }: { draft: OfferDraft }) {
  return (
    <>
      <input type="hidden" name="kind" value={draft.kind} />
      {draft.keepOrder && <input type="hidden" name="keepOrder" value="yes" />}
      <input type="hidden" name="title" value={draft.title} />
      <input type="hidden" name="about" value={draft.about} />
      <input type="hidden" name="conditions" value={draft.conditions} />
    </>
  );
}
