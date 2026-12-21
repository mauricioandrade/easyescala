import { Button } from "@/components/ui/button";
import { useCompanyFilterForm } from "@/hooks/useCompanyFilterForm";
import type { CompanyFilter } from "@/types/platform";
import { STATUS_FILTER_OPTIONS } from "@/utils/subscriptionOptions";
import { SelectField } from "../SelectField";
import { TextField } from "../TextField";

type CompanyFilterBarProps = {
  filter: CompanyFilter;
  onApply: (changes: { status?: string; q?: string }) => void;
};

export function CompanyFilterBar({ filter, onApply }: CompanyFilterBarProps) {
  const { register, onSubmit } = useCompanyFilterForm(filter, onApply);
  return (
    <form role="search" onSubmit={onSubmit} className="flex flex-wrap items-end gap-3">
      <div className="min-w-64 flex-1">
        <TextField id="company-search" label="Buscar por nome ou CNPJ" registration={register("q")} />
      </div>
      <SelectField id="company-status" label="Situação" options={STATUS_FILTER_OPTIONS}
        registration={register("status")} />
      <Button type="submit" variant="outline">Filtrar</Button>
    </form>
  );
}
