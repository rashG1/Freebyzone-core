export type ClaimResult =
  | { status: "valid"; title: string; detail: string }
  | { status: "refused"; title: string; detail: string };

export const sampleCodes = ["K7M 4QX", "P2R 8TB", "H5W 3NC", "D9L 6VF"];

const claims = new Map<string, ClaimResult>(Object.entries({
  K7M4QX: { status: "valid", title: "Give 1 free coffee", detail: "This claim is valid until 5 PM today. Any hot coffee, one cup." },
  P2R8TB: { status: "refused", title: "Already used", detail: "This QR code was used today at 2:41 PM. Each code works once." },
  H5W3NC: { status: "refused", title: "Not for this shop", detail: "This claim belongs to a different shop. Ask the customer to check the shop name." },
  D9L6VF: { status: "refused", title: "Expired", detail: "This claim ended at 5 PM yesterday." },
}));

export const cleanCode = (value: string) => value.toUpperCase().replace(/[^A-Z0-9]/g, "").slice(0, 64);

export function checkClaim(value: string, used: ReadonlySet<string> = new Set()): ClaimResult {
  const code = cleanCode(value);
  if (used.has(code)) return { status: "refused", title: "Already used", detail: "This QR code was used just now. Each code works once." };
  return claims.get(code) ?? { status: "refused", title: "We don't know this code", detail: "Check the code and try again. It must be a FreebyZone claim." };
}
