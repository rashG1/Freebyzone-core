type Value = string | string[] | undefined;

export const first = (value: Value) => (typeof value === "string" ? value : "");

export function pageNumber(value: Value) {
  const page = Number(first(value));
  return Number.isInteger(page) && page > 0 && page <= 1000 ? page : 0;
}

export function oneOf<T extends string>(value: Value, allowed: readonly T[]): T | undefined {
  return allowed.find((item) => item === first(value).toUpperCase());
}

export function pathWith(path: string, values: Record<string, string | number | undefined>) {
  const query = new URLSearchParams();
  for (const [name, value] of Object.entries(values)) if (value) query.set(name, String(value));
  return query.size > 0 ? `${path}?${query}` : path;
}
