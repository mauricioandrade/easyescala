import { Link } from "react-router";
import { EmployeeFilterBar } from "@/components/employee/EmployeeFilterBar";
import { EmployeeTable } from "@/components/employee/EmployeeTable";
import { buttonVariants } from "@/components/ui/button";
import { useEmployeeFilters } from "@/hooks/useEmployeeFilters";
import { ROUTES } from "@/utils/sessionRoutes";

export function EmployeeListView() {
  const { filter, hasFilter, apply, goToPage } = useEmployeeFilters();
  return (
    <section className="grid gap-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h1 className="text-2xl font-semibold">Funcionários</h1>
        <Link to={ROUTES.employeeNew} className={buttonVariants()}>Cadastrar funcionário</Link>
      </div>
      <EmployeeFilterBar filter={filter} onApply={apply} />
      <EmployeeTable filter={filter} hasFilter={hasFilter} onPageChange={goToPage} />
    </section>
  );
}
