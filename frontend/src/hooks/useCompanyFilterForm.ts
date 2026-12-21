import type { BaseSyntheticEvent } from "react";
import { useForm, type UseFormRegister } from "react-hook-form";
import type { CompanyFilter } from "@/types/platform";

type FilterValues = { q: string; status: string };

type CompanyFilterForm = {
  register: UseFormRegister<FilterValues>;
  onSubmit: (event?: BaseSyntheticEvent) => Promise<void>;
};

export function useCompanyFilterForm(
  filter: CompanyFilter,
  apply: (values: FilterValues) => void,
): CompanyFilterForm {
  const form = useForm<FilterValues>({ defaultValues: { q: filter.q ?? "", status: filter.status ?? "" } });
  return { register: form.register, onSubmit: form.handleSubmit(apply) };
}
