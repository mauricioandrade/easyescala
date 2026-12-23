import { useId, useState } from "react";
import { useDepartmentOptions } from "@/hooks/useDepartmentOptions";
import { departmentSelectOptions } from "@/utils/departmentSelectOptions";
import { QueryState } from "../QueryState";
import { DepartmentCoverage } from "./DepartmentCoverage";
import { LabeledSelect } from "./LabeledSelect";

export function CoveragePanel() {
  const id = useId();
  const departments = useDepartmentOptions();
  const [chosenId, setChosenId] = useState("");
  const options = departmentSelectOptions(departments.data ?? []);
  const departmentId = chosenId || (options[0]?.value ?? "");
  return (
    <QueryState isPending={departments.isPending} error={departments.error} isEmpty={departments.data?.length === 0}
      emptyMessage="Cadastre um setor para definir a cobertura dele." onRetry={() => void departments.refetch()}>
      <div className="grid gap-4">
        <div className="max-w-md">
          <LabeledSelect id={`${id}-department`} label="Setor" value={departmentId} options={options}
            onChange={setChosenId} />
        </div>
        {departmentId && <DepartmentCoverage key={departmentId} departmentId={departmentId} />}
      </div>
    </QueryState>
  );
}
