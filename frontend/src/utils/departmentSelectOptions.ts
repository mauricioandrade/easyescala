import type { SelectOption } from "@/components/SelectField";
import type { DepartmentOption } from "@/types/structure";

const PLACEHOLDER: SelectOption = { value: "", label: "Escolha o setor" };

type SelectRules = { excludedId?: string; alwaysAsk?: boolean };

export function departmentSelectOptions(departments: DepartmentOption[], rules: SelectRules = {}): SelectOption[] {
  const options = departments.filter((department) => department.id !== rules.excludedId).map((department) => ({
    value: department.id, label: `${department.establishmentName} · ${department.name}`,
  }));
  return options.length === 1 && !rules.alwaysAsk ? options : [PLACEHOLDER, ...options];
}
