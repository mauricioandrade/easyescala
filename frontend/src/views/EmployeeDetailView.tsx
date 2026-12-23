import { useParams } from "react-router";
import { QueryState } from "@/components/QueryState";
import { EmployeeDetailContent } from "@/components/employee/EmployeeDetailContent";
import { useEmployee } from "@/hooks/useEmployees";

export function EmployeeDetailView() {
  const { employeeId = "" } = useParams();
  const employee = useEmployee(employeeId);
  return (
    <section className="grid gap-4">
      <h1 className="text-2xl font-semibold">{employee.data?.data.name ?? "Funcionário"}</h1>
      <QueryState isPending={employee.isPending} error={employee.error} isEmpty={false} emptyMessage=""
        onRetry={() => void employee.refetch()}>
        {employee.data && <EmployeeDetailContent employee={employee.data} />}
      </QueryState>
    </section>
  );
}
