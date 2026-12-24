import { Choice } from "@/components/choice";
import { planPoints } from "@/components/plan-list";
import type { Plan } from "@/lib/api/types";

type PlanChoiceProps = { plans: Record<string, Plan>; chosen: string; onChoose: (code: string) => void; legend: string };

export function PlanChoice({ plans, chosen, onChoose, legend }: PlanChoiceProps) {
  return (
    <fieldset className="flex flex-col gap-2.5">
      <legend className="mb-2.5 font-bold">{legend}</legend>
      <div className="grid gap-2.5 md:grid-cols-2">
        {Object.entries(plans)
          .filter(([, plan]) => plan.ownRoom)
          .map(([code, plan]) => (
            <Choice key={code} name="plan" value={code} title={plan.name} checked={chosen === code} onChange={() => onChoose(code)}>
              <ul className="list-disc space-y-0.5 pl-5 text-sm">
                {planPoints(plan)
                  .slice(1)
                  .map((point) => (
                    <li key={point}>{point}</li>
                  ))}
              </ul>
            </Choice>
          ))}
      </div>
    </fieldset>
  );
}
