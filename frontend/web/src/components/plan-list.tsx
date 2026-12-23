import type { Plan } from "@/lib/api/types";
import { amount } from "@/lib/offer-text";

export function planPoints(plan: Plan) {
  return [
    plan.ownRoom ? "Your own room with a link, colour and pictures" : "Offers on the common dashboard, open to every visitor",
    `${amount(plan.liveOffers)} offers at the same time`,
    `Up to ${amount(plan.itemsPerOffer)} items in one offer`,
    `Each offer can stay open for ${plan.daysPerOffer} days`,
    ...(plan.ownRoom
      ? [
          `${plan.roomImages} pictures in your room`,
          `${plan.pinnedOffers} offers you can put at the top`,
          `Your room stays open for ${plan.roomDays} days, then you renew it`,
        ]
      : []),
    ...(plan.featured ? ["Shown first in the list of rooms"] : []),
  ];
}

export function PlanPoints({ plan }: { plan: Plan }) {
  return (
    <ul className="flex list-disc flex-col gap-1.5 pl-5">
      {planPoints(plan).map((point) => (
        <li key={point}>{point}</li>
      ))}
    </ul>
  );
}
