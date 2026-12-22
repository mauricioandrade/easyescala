import { Link } from "react-router";
import type { AppAccess, EmployeeSummary } from "@/types/employee";
import { employeePath } from "@/utils/sessionRoutes";
import type { Column } from "../DataTable";
import { EmployeeStatusBadge } from "./EmployeeStatusBadge";

const APP_ACCESS_LABELS: Record<AppAccess, string> = { NONE: "Sem convite", INVITED: "Convidado", ACTIVE: "Ativo" };

function postingOf(employee: EmployeeSummary): string {
  if (!employee.department) return "—";
  const establishment = employee.establishment ? `${employee.establishment.name} · ` : "";
  return `${establishment}${employee.department.name}`;
}

export const employeeColumns: Column<EmployeeSummary>[] = [
  {
    key: "name",
    header: "Nome",
    render: (employee) => (
      <Link to={employeePath(employee.id)} className="font-medium text-primary underline-offset-4 hover:underline">
        {employee.name}
      </Link>
    ),
  },
  { key: "cpf", header: "CPF", render: (employee) => employee.maskedCpf },
  { key: "jobTitle", header: "Cargo", render: (employee) => employee.jobTitle },
  { key: "department", header: "Setor", render: postingOf },
  {
    key: "status",
    header: "Situação",
    render: (employee) => (
      <EmployeeStatusBadge status={employee.status} scheduledDismissalDate={employee.scheduledDismissalDate} />
    ),
  },
  { key: "appAccess", header: "Acesso ao app", render: (employee) => APP_ACCESS_LABELS[employee.appAccess] },
];
