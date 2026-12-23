import Link from "next/link";

export function SectionTitle({ title, href, link }: { title: string; href?: string; link?: string }) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-x-4">
      <h2 className="text-3xl">{title}</h2>
      {href && (
        <Link href={href} className="flex min-h-11 items-center font-semibold text-link underline">
          {link}
        </Link>
      )}
    </div>
  );
}
