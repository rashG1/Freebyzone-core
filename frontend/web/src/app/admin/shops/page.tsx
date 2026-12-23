import type { Metadata } from "next";
import { ReviewBoard, type ReviewItem } from "@/components/dashboard/review-board";
import { Tabs } from "@/components/dashboard/tabs";
import { Pager } from "@/components/pager";
import { shopActions } from "@/lib/admin-actions";
import { getShops } from "@/lib/api/admin";
import { shopStatuses, type Shop } from "@/lib/api/types";
import { dateLabel } from "@/lib/dates";
import { oneOf, pageNumber, pathWith } from "@/lib/query";
import { requireRole } from "@/lib/session/user";

export const metadata: Metadata = { title: "Shops" };

const names: Record<Shop["status"], string> = { PENDING: "Waiting", APPROVED: "Approved", REFUSED: "Refused", SUSPENDED: "Suspended" };

const itemOf = (shop: Shop): ReviewItem => ({
  id: shop.id,
  name: shop.name,
  columns: [shop.place, dateLabel(shop.createdAt)],
  facts: [
    { label: "What they sell", text: shop.about },
    { label: "Address", text: shop.place },
    { label: "Phone", text: shop.phone, href: `tel:${shop.phone}` },
    ...(shop.reviewNote ? [{ label: "Last message to the shop", text: shop.reviewNote }] : []),
    ...(shop.status === "APPROVED" ? [{ label: "Public page", text: "Open the shop page", href: `/shops/${shop.id}` }] : []),
  ],
  actions: shopActions(shop),
});

export default async function AdminShopsPage({ searchParams }: PageProps<"/admin/shops">) {
  await requireRole("/admin/shops", ["ADMIN"]);
  const query = await searchParams;
  const status = oneOf(query.status, shopStatuses) ?? "PENDING";
  const page = pageNumber(query.page);
  const shops = await getShops(status, page);
  const link = (values: object) => pathWith("/admin/shops", { status: status.toLowerCase(), ...values });

  return (
    <>
      <div className="flex flex-col gap-1">
        <h1 className="text-5xl">Shops</h1>
        <p>Check that the shop is real before you approve it. Call the number if you are not sure.</p>
      </div>
      <Tabs label="Status" tabs={shopStatuses.map((id) => ({ label: names[id], href: pathWith("/admin/shops", { status: id.toLowerCase() }), current: id === status }))} />
      {shops.items.length === 0 && <p>{status === "PENDING" ? "No shops are waiting." : "No shops here."}</p>}
      <ReviewBoard key={status} items={shops.items.map(itemOf)} columns={["Shop", "Address", "Joined"]} noteLabel="Message to the shop" />
      <Pager page={page} more={shops.more} link={(next) => link({ page: next })} />
    </>
  );
}
