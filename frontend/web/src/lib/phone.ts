export function normalizePhone(input: string) {
  const value = input.replace(/[\s().-]/g, "");
  if (/^0\d{9}$/.test(value)) return `+94${value.slice(1)}`;
  if (/^00[1-9]\d+$/.test(value)) return `+${value.slice(2)}`;
  if (/^94\d{9}$/.test(value)) return `+${value}`;
  return value;
}
