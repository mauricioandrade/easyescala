import { useEmployees } from "@/hooks/useEmployees";
import type { EmployeeFilter } from "@/types/employee";
import { DataTable } from "../DataTable";
import { Pagination } from "../Pagination";
import { QueryState } from "../QueryState";
import { employeeColumns } from "./employeeColumns";

type EmployeeTableProps = { filter: EmployeeFilter; hasFilter: boolean; onPageChange: (page: number) => void };

export function EmployeeTable({ filter, hasFilter, onPageChange }: EmployeeTableProps) {
  const employees = useEmployees(filter);
  const emptyMessage = hasFilter
    ? "Nenhum funcionário encontrado com esses filtros."
    : "Nenhum funcionário cadastrado ainda.";
  return (
    <QueryState isPending={employees.isPending} error={employees.error}
      isEmpty={employees.data?.content.length === 0} emptyMessage={emptyMessage}
      onRetry={() => void employees.refetch()}>
      <DataTable caption="Funcionários" columns={employeeColumns} rows={employees.data?.content ?? []}
        getRowId={(employee) => employee.id} />
      <Pagination page={filter.page} totalPages={employees.data?.totalPages ?? 0} onPageChange={onPageChange} />
    </QueryState>
  );
}
