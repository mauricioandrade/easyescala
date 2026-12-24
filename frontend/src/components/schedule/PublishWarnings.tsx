import type { ScheduleGrid, Violation } from "@/types/scheduleGrid";
import { countLabel } from "@/utils/scheduleCells";
import { DISCLAIMER } from "@/utils/violationMessages";
import { ViolationSections } from "./ViolationSections";

export function PublishWarnings({ warnings, grid }: { warnings: Violation[]; grid: ScheduleGrid }) {
  if (warnings.length === 0) return <p>Nenhum aviso grave para confirmar.</p>;
  return (
    <>
      <p>
        Você vai publicar com {countLabel("LEGAL_WARNING", warnings.length)}. A sua confirmação fica registrada.
      </p>
      <ViolationSections violations={warnings} names={grid} />
      <p className="text-muted-foreground">{DISCLAIMER}</p>
    </>
  );
}
