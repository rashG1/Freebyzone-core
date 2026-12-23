const HEIGHT = 120;

export function VisitsChart({ visits }: { visits: { time: string; count: number }[] }) {
  const counts = visits.map((visit) => visit.count);
  const highest = Math.max(...counts);
  const lowest = Math.min(...counts);
  return (
    <ul className="grid grid-cols-6 items-end gap-1 sm:gap-2 text-center text-sm">
      {visits.map(({ time, count }) => {
        const bar = Math.round((count / highest) * HEIGHT);
        return (
          <li key={time} className="flex flex-col">
            <strong>{count}</strong>
            <svg aria-hidden="true" width="100%" height={bar}>
              <rect width="100%" height={bar} rx="4" className={count === lowest ? "fill-lotus" : "fill-[#d9a3b8]"} />
            </svg>
            <span className="pt-1.5 text-[11px] whitespace-nowrap sm:text-[13px]">{time}</span>
          </li>
        );
      })}
    </ul>
  );
}
