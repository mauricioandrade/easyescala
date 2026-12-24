import { useId } from "react";
import type { UseFormRegisterReturn } from "react-hook-form";
import type { GridRow } from "@/types/scheduleGrid";
import { FieldMessage } from "../FieldMessage";

type WarnedEmployeesProps = {
  employees: Pick<GridRow, "employeeId" | "name">[];
  registration: UseFormRegisterReturn;
  error?: string;
};

export function WarnedEmployees({ employees, registration, error }: WarnedEmployeesProps) {
  const errorId = useId();
  const { name, onChange, onBlur, ref } = registration;
  return (
    <fieldset aria-describedby={error ? errorId : undefined}>
      <legend className="mb-1 font-medium">Funcionários</legend>
      <div className="grid max-h-48 gap-2 overflow-y-auto overscroll-contain p-1">
        {employees.map((employee) => (
          <label key={employee.employeeId} className="flex items-center gap-2">
            <input type="checkbox" className="size-4 accent-primary" value={employee.employeeId} name={name}
              onChange={onChange} onBlur={onBlur} ref={ref} />
            {employee.name}
          </label>
        ))}
      </div>
      <FieldMessage id={errorId} message={error} />
    </fieldset>
  );
}
