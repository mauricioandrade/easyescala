import { useState } from "react";
import { useShiftActions } from "@/hooks/useShiftActions";
import { useShifts } from "@/hooks/useShifts";
import type { ArchiveStatus } from "@/types/structure";
import { CheckboxToggle } from "./CheckboxToggle";
import { ProblemAlert } from "../ProblemAlert";
import { QueryState } from "../QueryState";
import { ShiftDialog } from "./ShiftDialog";
import { ShiftList } from "./ShiftList";

const EMPTY: Record<ArchiveStatus, string> = {
  ACTIVE: "Nenhum turno cadastrado. Crie o primeiro, como M (manhã) ou T (tarde).",
  ARCHIVED: "Nenhum turno arquivado.",
};

export function ShiftsPanel() {
  const [status, setStatus] = useState<ArchiveStatus>("ACTIVE");
  const shifts = useShifts(status);
  const actions = useShiftActions();
  return (
    <div className="grid gap-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <CheckboxToggle label="Mostrar arquivados" checked={status === "ARCHIVED"}
          onChange={(checked) => setStatus(checked ? "ARCHIVED" : "ACTIVE")} />
        <ShiftDialog />
      </div>
      {actions.error && <ProblemAlert error={actions.error} />}
      <QueryState isPending={shifts.isPending} error={shifts.error} isEmpty={shifts.data?.length === 0}
        emptyMessage={EMPTY[status]} onRetry={() => void shifts.refetch()}>
        <ShiftList shifts={shifts.data ?? []} onToggleArchive={actions.toggleArchive} />
      </QueryState>
    </div>
  );
}
