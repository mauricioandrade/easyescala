import { Link } from "react-router";
import type { CompanySummary } from "@/types/platform";
import { formatCnpj } from "@/utils/formatCnpj";
import { formatDate } from "@/utils/formatDate";
import { platformCompanyPath } from "@/utils/sessionRoutes";
import type { Column } from "../DataTable";
import { StatusBadge } from "../StatusBadge";

function CompanyName({ company }: { company: CompanySummary }) {
  return (
    <div className="grid">
      <Link to={platformCompanyPath(company.id)} className="font-medium underline-offset-4 hover:underline">
        {company.tradeName ?? company.legalName}
      </Link>
      <span className="text-xs text-muted-foreground tabular-nums">{formatCnpj(company.cnpj)}</span>
    </div>
  );
}

function optionalBadge(status?: string) {
  return status ? <StatusBadge status={status} /> : "—";
}

export const COMPANY_COLUMNS: Column<CompanySummary>[] = [
  { key: "name", header: "Empresa", render: (company) => <CompanyName company={company} /> },
  { key: "status", header: "Situação", render: (company) => optionalBadge(company.status) },
  { key: "plan", header: "Plano", render: (company) => company.plan ?? "—" },
  {
    key: "employees",
    header: "Funcionários ativos",
    render: (company) => `${company.activeEmployees} de ${company.maxActiveEmployees ?? "—"}`,
  },
  { key: "trialEndsOn", header: "Fim do teste", render: (company) => formatDate(company.trialEndsOn) },
  {
    key: "invitation",
    header: "Convite do admin",
    render: (company) => optionalBadge(company.firstAdminInvitationStatus),
  },
];
