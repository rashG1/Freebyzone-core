const SERVICES = new Set(["businesses", "rooms", "offers", "claims", "redemptions"]);

export function isAllowedPath(path: string[]) {
  if (path.some((part) => !/^[\w-]+$/.test(part))) return false;
  return SERVICES.has(path[0] ?? "") || (path[0] === "auth" && path[1] === "admin");
}
