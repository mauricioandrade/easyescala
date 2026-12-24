import type { GridRow } from "@/types/scheduleGrid";
import { CheckboxToggle } from "../schedule-setup/CheckboxToggle";

type EmployeeChecklistProps = {
  employees: Pick<GridRow, "employeeId" | "name">[];
  chosen: string[];
  onChange: (employeeIds: string[]) => void;
};

export function EmployeeChecklist({ employees, chosen, onChange }: EmployeeChecklistProps) {
  const toggle = (employeeId: string, checked: boolean) =>
    onChange(checked ? [...chosen, employeeId] : chosen.filter((id) => id !== employeeId));
  return (
    <ul aria-label="Funcionários" className="grid max-h-60 gap-2 overflow-y-auto overscroll-contain p-1">
      {employees.map(({ employeeId, name }) => (
        <li key={employeeId}>
          <CheckboxToggle label={name} checked={chosen.includes(employeeId)}
            onChange={(checked) => toggle(employeeId, checked)} />
        </li>
      ))}
    </ul>
  );
}
