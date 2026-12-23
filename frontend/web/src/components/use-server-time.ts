"use client";

import { useEffect, useState } from "react";

export function useServerTime(serverNow: number) {
  const [now, setNow] = useState(serverNow);

  useEffect(() => {
    const difference = serverNow - Date.now();
    const timer = setInterval(() => setNow(Date.now() + difference), 1000);
    return () => clearInterval(timer);
  }, [serverNow]);

  return now;
}
