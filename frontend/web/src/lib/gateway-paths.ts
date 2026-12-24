const CORE = new Set(["shops", "rooms", "offers", "claims", "redemptions", "admin"]);

export function isAllowedPath(path: string[]) {
  if (path.some((part) => !/^[\w-]+$/.test(part))) return false;
  return CORE.has(path[0] ?? "") || (path[0] === "auth" && path[1] === "admin");
}
