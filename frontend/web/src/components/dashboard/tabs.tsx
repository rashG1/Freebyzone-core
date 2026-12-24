import Link from "next/link";

type Tab = { label: string; href: string; current: boolean };

export function Tabs({ label, tabs }: { label: string; tabs: Tab[] }) {
  return (
    <nav aria-label={label} className="flex flex-wrap gap-2">
      {tabs.map((tab) => (
        <Link
          key={tab.href}
          href={tab.href}
          aria-current={tab.current ? "true" : undefined}
          className={`flex min-h-11 items-center rounded-md border-2 border-royal px-4 text-[15px] font-semibold ${tab.current ? "bg-royal text-white" : "text-royal"}`}
        >
          {tab.label}
        </Link>
      ))}
    </nav>
  );
}
