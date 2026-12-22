import { QueryState } from "@/components/QueryState";
import { EmployeeCreateForm } from "@/components/employee/EmployeeCreateForm";
import { useDepartmentOptions } from "@/hooks/useDepartmentOptions";

const NO_DEPARTMENTS = "Nenhum setor disponível. Peça ao administrador para criar um setor antes de cadastrar.";

export function EmployeeCreateView() {
  const departments = useDepartmentOptions();
  return (
    <section className="grid gap-4">
      <h1 className="text-2xl font-semibold">Cadastrar funcionário</h1>
      <QueryState isPending={departments.isPending} error={departments.error}
        isEmpty={departments.data?.length === 0} emptyMessage={NO_DEPARTMENTS}
        onRetry={() => void departments.refetch()}>
        <EmployeeCreateForm departments={departments.data ?? []} />
      </QueryState>
    </section>
  );
}
