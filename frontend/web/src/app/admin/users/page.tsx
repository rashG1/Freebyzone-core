import type { Metadata } from "next";
import { ReviewBoard, type ReviewItem } from "@/components/dashboard/review-board";
import { SearchForm } from "@/components/dashboard/search-form";
import { Pager } from "@/components/pager";
import { userActions } from "@/lib/admin-actions";
import { getUsers } from "@/lib/api/admin";
import type { AdminUser } from "@/lib/api/types";
import { dateLabel } from "@/lib/dates";
import { first, pageNumber, pathWith } from "@/lib/query";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "People" };

const roleNames: Record<string, string> = { ADMIN: "Admin", SHOP_OWNER: "Shop owner", SHOP_STAFF: "Shop staff" };

const roleOf = (user: AdminUser) => user.roles.map((role) => roleNames[role]).filter(Boolean).join(", ") || "Customer";
const statusOf = (user: AdminUser) => (user.status === "ACTIVE" ? "Active" : "Suspended");

const itemOf = (user: AdminUser): ReviewItem => ({
  id: user.id,
  name: user.name,
  columns: [user.phone, roleOf(user), statusOf(user)],
  facts: [
    { label: "Phone", text: user.phone },
    { label: "Role", text: roleOf(user) },
    { label: "Status", text: statusOf(user) },
    { label: "Joined", text: dateLabel(user.joinedAt) },
    ...(user.roles.includes("ADMIN") ? [{ label: "Protected", text: "Admin accounts can't be changed here." }] : []),
  ],
  actions: userActions(user),
});

export default async function AdminUsersPage({ searchParams }: PageProps<"/admin/users">) {
  await requireRole("/admin/users", ["ADMIN"]);
  const query = await searchParams;
  const search = first(query.q).trim().slice(0, 80);
  const page = pageNumber(query.page);
  const users = await getUsers(search, page);

  return (
    <>
      <h1 className="text-5xl">People</h1>
      <SearchForm action="/admin/users" label="Search by name or phone number" placeholder="Nimali, or +9477" value={search} />
      {users.items.length === 0 && <p>Nobody matches your search.</p>}
      <ReviewBoard key={`${search} ${page}`} items={users.items.map(itemOf)} columns={["Name", "Phone", "Role", "Status"]} />
      <Pager page={page} more={users.more} link={(next) => pathWith("/admin/users", { q: search, page: next })} />
    </>
  );
}
