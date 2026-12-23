"use client";

import { useEffect, useRef, useState } from "react";

const SCAN_EVERY_MS = 150;
const MAX_SIDE = 720;

const problems: Record<string, string> = {
  NotAllowedError: "The camera is blocked. Allow it in your browser, or type the code.",
  NotFoundError: "This device has no camera. Type the code.",
  NotReadableError: "Another app is using the camera. Close it, or type the code.",
};

type QrCameraProps = { onCode: (code: string) => void; onProblem: (message: string) => void };

export function QrCamera({ onCode, onProblem }: QrCameraProps) {
  const video = useRef<HTMLVideoElement>(null);
  const handlers = useRef({ onCode, onProblem });
  const [ready, setReady] = useState(false);

  useEffect(() => {
    handlers.current = { onCode, onProblem };
  });

  useEffect(() => {
    let stopped = false;
    let timer: ReturnType<typeof setTimeout> | undefined;
    let stream: MediaStream | undefined;
    const canvas = document.createElement("canvas");
    const context = canvas.getContext("2d", { willReadFrequently: true });

    async function start() {
      try {
        if (!navigator.mediaDevices) throw new DOMException("", "NotFoundError");
        const [{ default: decodeQR }, opened] = await Promise.all([
          import("qr/decode.js"),
          navigator.mediaDevices.getUserMedia({ video: { facingMode: "environment" } }),
        ]);
        stream = opened;
        if (stopped || !video.current) return stop();
        video.current.srcObject = stream;
        await video.current.play();
        setReady(true);
        read(decodeQR);
      } catch (error) {
        stop();
        if (stopped) return;
        const name = error instanceof DOMException ? error.name : "";
        handlers.current.onProblem(problems[name] ?? "The camera didn't start. Type the code.");
      }
    }

    function read(decodeQR: (image: ImageData) => string) {
      if (stopped || !video.current || !context) return;
      const { videoWidth, videoHeight } = video.current;
      const scale = Math.min(1, MAX_SIDE / Math.max(videoWidth, videoHeight, 1));
      if (videoWidth > 0) {
        canvas.width = Math.round(videoWidth * scale);
        canvas.height = Math.round(videoHeight * scale);
        context.drawImage(video.current, 0, 0, canvas.width, canvas.height);
        try {
          return handlers.current.onCode(decodeQR(context.getImageData(0, 0, canvas.width, canvas.height)));
        } catch {}
      }
      timer = setTimeout(() => read(decodeQR), SCAN_EVERY_MS);
    }

    function stop() {
      for (const track of stream?.getTracks() ?? []) track.stop();
    }

    void start();
    return () => {
      stopped = true;
      clearTimeout(timer);
      stop();
    };
  }, []);

  return (
    <div className="relative overflow-hidden rounded-xl bg-black">
      <video ref={video} muted playsInline aria-label="Camera view" className="aspect-square w-full object-cover" />
      <div aria-hidden="true" className="absolute inset-[18%] rounded-xl border-4 border-white" />
      {!ready && <p className="absolute inset-x-0 bottom-4 text-center">Starting the camera</p>}
    </div>
  );
}
