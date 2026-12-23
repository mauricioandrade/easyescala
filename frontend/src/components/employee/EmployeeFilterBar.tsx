import { Button } from "@/components/ui/button";
import { useDepartmentOptions } from "@/hooks/useDepartmentOptions";
import { useEmployeeFilterForm } from "@/hooks/useEmployeeFilterForm";
import type { EmployeeFilterChanges } from "@/hooks/useEmployeeFilters";
import type { EmployeeFilter } from "@/types/employee";
import { departmentFilterOptions, establishmentOptions, STATUS_OPTIONS } from "@/utils/employeeFilterOptions";
import { SelectField } from "../SelectField";
import { TextField } from "../TextField";

type EmployeeFilterBarProps = { filter: EmployeeFilter; onApply: (changes: EmployeeFilterChanges) => void };

export function EmployeeFilterBar({ filter, onApply }: EmployeeFilterBarProps) {
  const { register, onSubmit } = useEmployeeFilterForm(filter, onApply);
  const departments = useDepartmentOptions().data ?? [];
  return (
    <form role="search" onSubmit={onSubmit} className="flex flex-wrap items-end gap-3">
      <div className="min-w-64 flex-1">
        <TextField id="employee-search" label="Buscar por nome ou CPF" registration={register("q")} />
      </div>
      <SelectField id="employee-establishment" label="Unidade" options={establishmentOptions(departments)}
        registration={register("establishmentId")} />
      <SelectField id="employee-department-filter" label="Setor" options={departmentFilterOptions(departments)}
        registration={register("departmentId")} />
      <SelectField id="employee-status" label="Situação" options={STATUS_OPTIONS} registration={register("status")} />
      <Button type="submit" variant="outline">Filtrar</Button>
    </form>
  );
}
