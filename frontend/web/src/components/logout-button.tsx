"use client";

import { useState } from "react";
import { postAuth } from "@/lib/api-client";

export function LogoutButton({ className = "" }: { className?: string }) {
  const [leaving, setLeaving] = useState(false);

  async function logout() {
    setLeaving(true);
    const problem = await postAuth("logout");
    if (problem) setLeaving(false);
    else window.location.replace("/");
  }

  return (
    <button type="button" onClick={logout} disabled={leaving} className={`min-h-11 rounded-md border-2 border-white px-4 font-bold ${className}`}>
      Log out
    </button>
  );
}
