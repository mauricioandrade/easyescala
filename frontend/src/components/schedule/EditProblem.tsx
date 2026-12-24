import { Button } from "@/components/ui/button";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { errorMessage, isStaleData } from "@/utils/apiErrors";
import { refusedViolations } from "@/utils/refusedViolations";
import { FormAlert } from "../FormAlert";
import { ViolationSections } from "./ViolationSections";

type EditProblemProps = { error: Error | null; grid: ScheduleGrid; onReload: () => void };

export function EditProblem({ error, grid, onReload }: EditProblemProps) {
  if (!error) return null;
  return (
    <div className="grid gap-3">
      <FormAlert message={errorMessage(error)} />
      <ViolationSections violations={refusedViolations(error)} names={grid} />
      {isStaleData(error) && (
        <Button type="button" variant="outline" size="sm" className="w-fit" onClick={onReload}>
          Recarregar escala
        </Button>
      )}
    </div>
  );
}
