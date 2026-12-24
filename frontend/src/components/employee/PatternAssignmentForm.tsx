import { useId } from "react";
import { Button } from "@/components/ui/button";
import { usePatternAssignmentForm } from "@/hooks/usePatternAssignmentForm";
import type { EmployeeDetail } from "@/types/employee";
import type { PatternAssignment } from "@/types/employeeSchedule";
import type { SchedulePattern, Shift } from "@/types/schedule";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { AssignmentFields } from "./AssignmentFields";
import { AssignmentPreview } from "./AssignmentPreview";

type PatternAssignmentFormProps = {
  employee: EmployeeDetail;
  current?: PatternAssignment;
  patterns: SchedulePattern[];
  shifts: Shift[];
  onDone: () => void;
};

export function PatternAssignmentForm({ employee, current, patterns, shifts, onDone }: PatternAssignmentFormProps) {
  const id = useId();
  const form = usePatternAssignmentForm({ employeeId: employee.id, patterns, current }, onDone);
  const { preview } = form;
  return (
    <form noValidate onSubmit={form.onSubmit} onChange={preview.clear}
      className="grid max-h-[70svh] gap-4 overflow-y-auto overscroll-contain p-1">
      <FormAlert message={form.serverError} />
      <AssignmentFields id={id} form={form} patterns={patterns} shifts={shifts} />
      <Button type="button" variant="outline" disabled={preview.isPending} onClick={preview.show}>
        {preview.isPending ? "Calculando…" : "Ver prévia"}
      </Button>
      {preview.data && <AssignmentPreview preview={preview.data} shifts={shifts} employee={employee} />}
      <SubmitButton label="Atribuir" pendingLabel="Atribuindo…" isPending={form.isPending} />
    </form>
  );
}
