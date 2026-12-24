const ZONE = "Asia/Colombo";
const ZONE_OFFSET = "+05:30";
const DAY_MS = 24 * 60 * 60 * 1000;

type Time = string | number;

const parts = new Intl.DateTimeFormat("en-GB", { timeZone: ZONE, weekday: "long", day: "numeric", month: "long" });
const short = new Intl.DateTimeFormat("en-GB", { timeZone: ZONE, weekday: "short" });
const clock = new Intl.DateTimeFormat("en-US", { timeZone: ZONE, hour: "numeric", minute: "2-digit" });
const local = new Intl.DateTimeFormat("sv-SE", { timeZone: ZONE, dateStyle: "short", timeStyle: "short" });

const millis = (time: Time) => new Date(time).getTime();

export function dateLabel(time: Time) {
  const found = Object.fromEntries(parts.formatToParts(millis(time)).map(({ type, value }) => [type, value]));
  return `${found.weekday}, ${found.day} ${found.month}`;
}

export function dayLabel(daysFromNow = 0, now = Date.now()) {
  return dateLabel(now + daysFromNow * DAY_MS);
}

export function weekdayLabel(day: string) {
  return short.format(millis(`${day}T12:00:00${ZONE_OFFSET}`));
}

export function clockLabel(time: Time) {
  return clock.format(millis(time)).replace(/\s/g, " ").replace(":00", "");
}

export function whenLabel(time: Time, now = Date.now()) {
  const day = (value: number) => localDateTime(value).slice(0, 10);
  const wanted = day(millis(time));
  if (wanted === day(now)) return `today, ${clockLabel(time)}`;
  if (wanted === day(now + DAY_MS)) return `tomorrow, ${clockLabel(time)}`;
  return `${dateLabel(time)}, ${clockLabel(time)}`;
}

export function localDateTime(time: Time = Date.now()) {
  return local.format(millis(time)).replace(" ", "T");
}

export function localDayAt(daysFromNow: number, clockTime: string, now = Date.now()) {
  return `${localDateTime(now + daysFromNow * DAY_MS).slice(0, 10)}T${clockTime}`;
}

export function toInstant(localTime: string) {
  return new Date(`${localTime}:00${ZONE_OFFSET}`).toISOString();
}

export function countdown(ms: number) {
  const seconds = Math.max(0, Math.ceil(ms / 1000));
  const two = (value: number) => String(value).padStart(2, "0");
  const hours = Math.floor(seconds / 3600);
  return `${hours > 0 ? `${hours}:` : ""}${two(Math.floor(seconds / 60) % 60)}:${two(seconds % 60)}`;
}

export const currentTime = () => Date.now();
