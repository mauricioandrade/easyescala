import { useState } from "react";
import { usePatterns } from "@/hooks/usePatterns";
import { useShifts } from "@/hooks/useShifts";
import type { EmployeeDetail } from "@/types/employee";
import type { PatternAssignment } from "@/types/employeeSchedule";
import { QueryState } from "../QueryState";
import { FormDialog } from "../structure/FormDialog";
import { PatternAssignmentForm } from "./PatternAssignmentForm";

const DESCRIPTION = "O padrão monta os próximos rascunhos. Escalas já geradas só mudam se você regerar o funcionário.";

type PatternAssignmentDialogProps = { employee: EmployeeDetail; current?: PatternAssignment };

export function PatternAssignmentDialog({ employee, current }: PatternAssignmentDialogProps) {
  const [isOpen, setIsOpen] = useState(false);
  const patterns = usePatterns("ACTIVE");
  const shifts = useShifts("ACTIVE");
  const reload = () => {
    void patterns.refetch();
    void shifts.refetch();
  };
  const label = current ? "Trocar padrão" : "Atribuir padrão";
  return (
    <FormDialog open={isOpen} onOpenChange={setIsOpen} trigger={{ label, variant: "outline" }}
      heading={{ title: label, description: DESCRIPTION }}>
      <QueryState isPending={patterns.isPending || shifts.isPending} error={patterns.error ?? shifts.error}
        isEmpty={patterns.data?.length === 0} onRetry={reload}
        emptyMessage="Nenhum padrão cadastrado. O administrador cria os padrões em Configurar escala.">
        <PatternAssignmentForm employee={employee} current={current} patterns={patterns.data ?? []}
          shifts={shifts.data ?? []} onDone={() => setIsOpen(false)} />
      </QueryState>
    </FormDialog>
  );
}
