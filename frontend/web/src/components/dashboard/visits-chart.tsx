import { weekdayLabel } from "@/lib/dates";
import { amount } from "@/lib/offer-text";

const HEIGHT = 110;
const SMALLEST = 3;

export function VisitsChart({ visits }: { visits: { day: string; visits: number }[] }) {
  const highest = Math.max(1, ...visits.map((item) => item.visits));
  return (
    <ul className="grid grid-flow-col items-end gap-1 text-center text-sm sm:gap-2">
      {visits.map(({ day, visits: count }) => {
        const bar = Math.max(SMALLEST, Math.round((count / highest) * HEIGHT));
        return (
          <li key={day} className="flex min-w-0 flex-col">
            <strong>{amount(count)}</strong>
            <svg aria-hidden="true" width="100%" height={bar}>
              <rect width="100%" height={bar} rx="3" className={count === highest ? "fill-lotus" : "fill-[#d9a3b8]"} />
            </svg>
            <span className="pt-1.5 text-[13px]">{weekdayLabel(day)}</span>
          </li>
        );
      })}
    </ul>
  );
}
