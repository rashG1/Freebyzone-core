export const roles = ["CUSTOMER", "SHOP_OWNER", "SHOP_STAFF", "ADMIN"] as const;
export type Role = (typeof roles)[number];

const areas = [
  { href: "/admin", label: "Admin", roles: ["ADMIN"] },
  { href: "/shop", label: "My shop", roles: ["SHOP_OWNER", "SHOP_STAFF"] },
] as const satisfies { href: string; label: string; roles: Role[] }[];

export type Area = { href: string; label: string };

export function hasRole(userRoles: readonly Role[], allowed: readonly Role[]) {
  return allowed.some((role) => userRoles.includes(role));
}

export function areasFor(userRoles: readonly Role[]): Area[] {
  return areas.filter((area) => hasRole(userRoles, area.roles)).map(({ href, label }) => ({ href, label }));
}

export function homeFor(userRoles: readonly Role[]) {
  return areasFor(userRoles)[0]?.href ?? "/";
}
