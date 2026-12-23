"use client";

import { useRouter } from "next/navigation";
import { useState, type ChangeEvent } from "react";
import { FormMessage } from "@/components/form-message";
import { Photo } from "@/components/photo";
import { useAction } from "@/components/use-action";
import type { Room } from "@/lib/api/types";
import { shrinkPicture } from "@/lib/shrink-picture";

export function RoomPictures({ room }: { room: Room }) {
  const router = useRouter();
  const { busy, problem, send, setProblem } = useAction();
  const [preparing, setPreparing] = useState(false);
  const path = `rooms/${room.id}`;
  const left = room.imageLimit - room.images.length;
  const adding = busy || preparing;

  async function add(event: ChangeEvent<HTMLInputElement>) {
    const input = event.currentTarget;
    const file = input.files?.[0];
    if (!file) return;
    setPreparing(true);
    const picture = await shrinkPicture(file).catch(() => null);
    setPreparing(false);
    input.value = "";
    if (!picture) return setProblem("This file can't be used as a picture. Choose a photo.");
    const form = new FormData();
    form.set("file", picture);
    if (await send("POST", `${path}/images`, form)) router.refresh();
  }

  async function change(method: "PUT" | "DELETE", target: string, body?: object) {
    if (await send(method, `${path}/${target}`, body)) router.refresh();
  }

  return (
    <section className="flex flex-col gap-4">
      <div className="flex flex-col gap-1">
        <h2 className="text-3xl">Pictures</h2>
        <p>
          {room.images.length} of {room.imageLimit} used. The banner is the big picture at the top of your room.
        </p>
      </div>
      <FormMessage text={problem} />
      {room.images.length > 0 && (
        <ul className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {room.images.map((id, index) => (
            <li key={id} className="flex flex-col overflow-hidden rounded-xl bg-tint">
              <Photo id={id} alt={`Picture ${index + 1}`} sizes="(min-width: 1280px) 300px, (min-width: 640px) 50vw, 100vw" className="aspect-[2/1] w-full" />
              <div className="flex flex-wrap items-center justify-between gap-x-3 px-4 py-2">
                {id === room.bannerId ? (
                  <strong>Banner</strong>
                ) : (
                  <button type="button" disabled={busy} onClick={() => change("PUT", "banner", { imageId: id })} className="min-h-11 font-semibold text-link underline">
                    Use as banner
                  </button>
                )}
                <button
                  type="button"
                  disabled={busy}
                  onClick={() => change("DELETE", `images/${id}`)}
                  aria-label={`Delete picture ${index + 1}`}
                  className="min-h-11 font-semibold text-link underline"
                >
                  Delete
                </button>
              </div>
            </li>
          ))}
        </ul>
      )}
      {left > 0 ? (
        <label
          className={`btn cursor-pointer self-start bg-ink text-white has-focus-visible:outline-3 has-focus-visible:outline-offset-2 has-focus-visible:outline-info ${adding ? "opacity-65" : ""}`}
        >
          {adding ? "Adding your picture" : "Add a picture"}
          <input type="file" accept="image/*" disabled={adding} onChange={add} className="sr-only" />
        </label>
      ) : (
        <p className="font-semibold">Your room has all the pictures its plan allows.</p>
      )}
    </section>
  );
}
