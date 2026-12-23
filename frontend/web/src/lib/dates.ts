const ZONE = "Asia/Colombo";
const DAY_MS = 24 * 60 * 60 * 1000;

const parts = new Intl.DateTimeFormat("en-GB", { timeZone: ZONE, weekday: "long", day: "numeric", month: "long" });
const local = new Intl.DateTimeFormat("sv-SE", { timeZone: ZONE, dateStyle: "short", timeStyle: "short" });

export function dayLabel(daysFromNow = 0, now = Date.now()) {
  const found = Object.fromEntries(
    parts.formatToParts(now + daysFromNow * DAY_MS).map(({ type, value }) => [type, value]),
  );
  return `${found.weekday}, ${found.day} ${found.month}`;
}

export function localDateTime(time = Date.now()) {
  return local.format(time).replace(" ", "T");
}

export function localDayAt(daysFromNow: number, clock: string, now = Date.now()) {
  return `${localDateTime(now + daysFromNow * DAY_MS).slice(0, 10)}T${clock}`;
}
