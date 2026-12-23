import type { BaseSyntheticEvent } from "react";
import { useForm, type UseFormRegister } from "react-hook-form";
import type { EmployeeFilter } from "@/types/employee";
import type { EmployeeFilterChanges } from "./useEmployeeFilters";

type FilterValues = Required<EmployeeFilterChanges>;

type EmployeeFilterForm = {
  register: UseFormRegister<FilterValues>;
  onSubmit: (event?: BaseSyntheticEvent) => Promise<void>;
};

export function useEmployeeFilterForm(
  filter: EmployeeFilter,
  apply: (values: EmployeeFilterChanges) => void,
): EmployeeFilterForm {
  const form = useForm<FilterValues>({
    defaultValues: {
      q: filter.q ?? "",
      establishmentId: filter.establishmentId ?? "",
      departmentId: filter.departmentId ?? "",
      status: filter.status,
    },
  });
  return { register: form.register, onSubmit: form.handleSubmit(apply) };
}
