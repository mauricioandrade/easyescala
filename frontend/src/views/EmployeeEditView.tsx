import { useParams } from "react-router";
import { QueryState } from "@/components/QueryState";
import { EmployeeEditForm } from "@/components/employee/EmployeeEditForm";
import { EmployeeWarnings } from "@/components/employee/EmployeeWarnings";
import { useEmployee } from "@/hooks/useEmployees";

const READ_ONLY = "Você pode ver este funcionário, mas só pode alterar os dados depois que ele entrar no seu setor.";

export function EmployeeEditView() {
  const { employeeId = "" } = useParams();
  const employee = useEmployee(employeeId);
  const detail = employee.data?.data;
  return (
    <section className="grid gap-4">
      <h1 className="text-2xl font-semibold">{detail?.name ?? "Funcionário"}</h1>
      <QueryState isPending={employee.isPending} error={employee.error} isEmpty={false} emptyMessage=""
        onRetry={() => void employee.refetch()}>
        <EmployeeWarnings warnings={detail?.warnings ?? []} />
        {detail?.readOnly && <p className="text-sm text-muted-foreground">{READ_ONLY}</p>}
        {employee.data && !detail?.readOnly && <EmployeeEditForm key={employee.data.etag} employee={employee.data} />}
      </QueryState>
    </section>
  );
}
