import { Button } from "@/components/ui/button";
import { useRegenerateDialog } from "@/hooks/useRegenerateDialog";
import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { FormDialog } from "../structure/FormDialog";
import { EditProblem } from "./EditProblem";
import { EmployeeChecklist } from "./EmployeeChecklist";

const TRIGGER = { label: "Regerar funcionários", variant: "outline" as const };
const HEADING = {
  title: "Regerar funcionários",
  description: "O mês dos escolhidos volta ao padrão. As mudanças feitas à mão nos dias deles se perdem.",
};

export function RegenerateDialog({ schedule }: { schedule: Versioned<ScheduleGrid> }) {
  const dialog = useRegenerateDialog(schedule);
  return (
    <FormDialog open={dialog.isOpen} onOpenChange={dialog.changeOpen} heading={HEADING} trigger={TRIGGER}>
      <EditProblem error={dialog.error} grid={schedule.data} onReload={dialog.reload} />
      <EmployeeChecklist employees={schedule.data.rows} chosen={dialog.chosen} onChange={dialog.choose} />
      <Button variant="destructive" disabled={dialog.chosen.length === 0 || dialog.isPending} onClick={dialog.confirm}>
        {dialog.isPending ? "Regerando…" : "Regerar e perder as mudanças"}
      </Button>
    </FormDialog>
  );
}
