import Link from "next/link";

const links = [
  { href: "/", label: "All offers" },
  { href: "/rooms", label: "Shop rooms" },
  { href: "/plans", label: "For shops" },
];

export function SiteFooter() {
  return (
    <footer className="bg-lotus-dark px-4 py-6 text-white">
      <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-x-6 gap-y-2 text-[15px]">
        <p>Free offers and discounts from shops in Sri Lanka.</p>
        <nav aria-label="More" className="flex flex-wrap gap-x-5">
          {links.map(({ href, label }) => (
            <Link key={href} href={href} className="flex min-h-11 items-center font-semibold underline">
              {label}
            </Link>
          ))}
        </nav>
      </div>
    </footer>
  );
}
