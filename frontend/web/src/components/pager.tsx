import Link from "next/link";

type PagerProps = { page: number; more: boolean; link: (page: number) => string };

const look = "flex min-h-11 items-center rounded-md border-2 border-ink px-4 font-semibold";

export function Pager({ page, more, link }: PagerProps) {
  if (page === 0 && !more) return null;
  return (
    <nav aria-label="Pages" className="flex items-center gap-3">
      {page > 0 && (
        <Link href={link(page - 1)} className={look}>
          Previous
        </Link>
      )}
      <span>Page {page + 1}</span>
      {more && (
        <Link href={link(page + 1)} className={look}>
          Next
        </Link>
      )}
    </nav>
  );
}
