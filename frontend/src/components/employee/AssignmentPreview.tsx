import type { EmployeeDetail } from "@/types/employee";
import type { AssignmentPreview as Preview } from "@/types/employeeSchedule";
import type { Shift } from "@/types/schedule";
import { toneShifts } from "@/utils/scheduleTones";
import { DISCLAIMER } from "@/utils/violationMessages";
import { ViolationSections } from "../schedule/ViolationSections";
import { PreviewDay } from "./PreviewDay";

type AssignmentPreviewProps = { preview: Preview; shifts: Shift[]; employee: EmployeeDetail };

export function AssignmentPreview({ preview, shifts, employee }: AssignmentPreviewProps) {
  const byId = new Map(toneShifts(shifts).map((shift) => [shift.id, shift]));
  const rows = [{ employeeId: employee.id, name: employee.name }];
  return (
    <section aria-label="Prévia" className="grid gap-3">
      <p role="status" className="text-sm font-medium">
        {preview.violations.length === 0 ? "Próximas 4 semanas sem avisos." : "Próximas 4 semanas, com avisos."}
      </p>
      <ol aria-label="Dias da prévia" className="grid grid-cols-7 gap-1">
        {preview.days.map((day) => <PreviewDay key={day.date} day={day} shift={byId.get(day.shiftId ?? "")} />)}
      </ol>
      <ViolationSections violations={preview.violations} names={{ shifts, rows }} />
      {preview.violations.length > 0 && <p className="text-sm text-muted-foreground">{DISCLAIMER}</p>}
    </section>
  );
}
