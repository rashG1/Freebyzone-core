"use client";

import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import { PlanChoice } from "@/components/dashboard/plan-choice";
import { Field } from "@/components/field";
import { FormMessage } from "@/components/form-message";
import { RoomPicture } from "@/components/room-picture";
import { TextArea } from "@/components/text-area";
import { useAction } from "@/components/use-action";
import { roomColors, type Plan, type Room, type RoomColor } from "@/lib/api/types";
import { problemsOf, type Problems } from "@/lib/form-problems";
import { roomLooks } from "@/lib/looks";
import { linkFrom, roomSchema } from "@/lib/shop-form";

type RoomFormProps = { room?: Room; plans?: Record<string, Plan>; shop?: { name: string; about: string } };

export function RoomForm({ room, plans, shop }: RoomFormProps) {
  const router = useRouter();
  const { busy, problem, send } = useAction();
  const [problems, setProblems] = useState<Problems>({});
  const [saved, setSaved] = useState(false);
  const [plan, setPlan] = useState(() => Object.keys(plans ?? {}).find((code) => plans?.[code]?.ownRoom) ?? "");
  const [name, setName] = useState(room?.name ?? shop?.name ?? "");
  const [about, setAbout] = useState(room?.about ?? shop?.about ?? "");
  const [link, setLink] = useState(room?.link ?? linkFrom(shop?.name ?? ""));
  const [color, setColor] = useState<RoomColor>(room?.color ?? "LOTUS");
  const linkFixed = Boolean(room?.plan);

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSaved(false);
    const parsed = roomSchema.safeParse({ name, about, link, color });
    setProblems(problemsOf(parsed.error));
    if (!parsed.success) return;
    if (room) {
      if (!(await send("PUT", `rooms/${room.id}`, parsed.data))) return;
      setSaved(true);
      return router.refresh();
    }
    const created = (await send("POST", "rooms", { plan, room: parsed.data })) as { id: string } | null;
    if (!created) return;
    router.push(`/shop/rooms/${created.id}`);
    router.refresh();
  }

  return (
    <form noValidate onSubmit={save} onChange={() => setSaved(false)} className="flex flex-col gap-8 lg:flex-row lg:items-start">
      <div className="flex min-w-0 flex-col gap-5 lg:flex-3">
        {plans && <PlanChoice legend="Choose a plan" plans={plans} chosen={plan} onChoose={setPlan} />}
        <Field id="name" label="Room name" maxLength={60} value={name} onChange={(event) => setName(event.target.value)} error={problems.name} />
        <Field
          id="link"
          label="Link"
          maxLength={40}
          autoCapitalize="none"
          spellCheck={false}
          readOnly={linkFixed}
          value={link}
          onChange={(event) => setLink(event.target.value)}
          hint={linkFixed ? "An approved room keeps its link, so shared links always work." : `Your page will be /rooms/${link || "your-link"}`}
          error={problems.link}
        />
        <TextArea id="about" label="About this room" maxLength={500} value={about} onChange={(event) => setAbout(event.target.value)} error={problems.about} />
        <fieldset className="flex flex-col gap-2.5">
          <legend className="mb-2.5 font-semibold">Colour</legend>
          <div className="flex flex-wrap gap-3">
            {roomColors.map((id) => (
              <label key={id} className="flex cursor-pointer flex-col items-center gap-1 text-sm">
                <input type="radio" name="color" value={id} checked={color === id} onChange={() => setColor(id)} className="peer sr-only" />
                <span
                  className={`size-12 rounded-full outline-offset-3 peer-checked:outline-4 peer-checked:outline-ink peer-focus-visible:outline-4 peer-focus-visible:outline-info ${roomLooks[id].band}`}
                />
                {roomLooks[id].name}
              </label>
            ))}
          </div>
        </fieldset>
      </div>
      <div className="flex min-w-0 flex-col gap-4 lg:sticky lg:top-4 lg:flex-2">
        <h2 className="font-sans text-base">What customers will see</h2>
        <div className={`overflow-hidden rounded-xl text-white ${roomLooks[color].band}`}>
          <RoomPicture room={{ bannerId: room?.bannerId ?? null, color, name }} sizes="(min-width: 1024px) 400px, 100vw" className="aspect-[2/1] w-full" />
          <div className="flex flex-col gap-1.5 p-4">
            <p className="font-display text-4xl font-bold leading-none wrap-anywhere">{name || "Room name"}</p>
            <p className="text-[15px] wrap-anywhere">{about || "About this room"}</p>
          </div>
        </div>
        <FormMessage text={Object.keys(problems).length > 0 ? "Please check the marked fields." : problem} />
        <button type="submit" disabled={busy} className="btn bg-lotus text-lg text-white">
          {busy ? "Saving" : room ? "Save changes" : "Ask for this room"}
        </button>
        <p role="status" className="font-semibold text-info">
          {saved && "Saved."}
        </p>
      </div>
    </form>
  );
}
