import type { SelectOption } from "@/components/SelectField";
import type { DepartmentOption } from "@/types/structure";

export const STATUS_OPTIONS: SelectOption[] = [
  { value: "CURRENT", label: "Atuais" },
  { value: "DISMISSED", label: "Desligados" },
];

export function establishmentOptions(departments: DepartmentOption[]): SelectOption[] {
  const unique = new Map(departments.map((department) => [department.establishmentId, department.establishmentName]));
  return [{ value: "", label: "Todas" }, ...[...unique].map(([value, label]) => ({ value, label }))];
}

export function departmentFilterOptions(departments: DepartmentOption[]): SelectOption[] {
  return [
    { value: "", label: "Todos" },
    ...departments.map((department) => ({
      value: department.id, label: `${department.establishmentName} · ${department.name}`,
    })),
  ];
}
