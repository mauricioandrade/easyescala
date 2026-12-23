import type { EmployeeDetail } from "@/types/employee";
import { formatCpf } from "@/utils/formatCpf";
import { formatDate } from "@/utils/formatDate";
import { DetailField } from "../DetailField";

function conditionsOf(employee: EmployeeDetail): string {
  const conditions = [employee.unhealthy && "Insalubre", employee.hypersufficient && "Hipersuficiente"];
  return conditions.filter(Boolean).join(", ") || "Nenhuma";
}

export function EmployeeDataList({ employee }: { employee: EmployeeDetail }) {
  const department = employee.department;
  return (
    <section aria-labelledby="data-title" className="grid content-start gap-3 rounded-lg border bg-background p-4">
      <h2 id="data-title" className="font-medium">Dados</h2>
      <dl className="grid gap-3 sm:grid-cols-2">
        <DetailField label="CPF" value={formatCpf(employee.cpf)} />
        <DetailField label="E-mail" value={employee.email} />
        <DetailField label="Cargo" value={employee.jobTitle} />
        <DetailField label="Horas por semana" value={`${employee.weeklyContractHours} h`} />
        <DetailField label="Setor" value={`${department.establishmentName} · ${department.name}`} />
        <DetailField label="Admissão" value={formatDate(employee.admissionDate)} />
        <DetailField label="Condições" value={conditionsOf(employee)} />
      </dl>
    </section>
  );
}
