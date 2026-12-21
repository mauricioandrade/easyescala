import type { CompanyDetail } from "@/types/platform";
import { formatCnpj } from "@/utils/formatCnpj";
import { formatDate } from "@/utils/formatDate";
import { StatusBadge } from "../StatusBadge";

function Item({ label, value }: { label: string; value: React.ReactNode }) {
  return (
    <div className="grid gap-0.5">
      <dt className="text-xs text-muted-foreground">{label}</dt>
      <dd className="text-sm">{value}</dd>
    </div>
  );
}

export function CompanyOverview({ company }: { company: CompanyDetail }) {
  return (
    <dl className="grid gap-4 rounded-xl border p-4 sm:grid-cols-3">
      <Item label="CNPJ" value={<span className="tabular-nums">{formatCnpj(company.cnpj)}</span>} />
      <Item label="Razão social" value={company.legalName} />
      <Item label="Local" value={`${company.city}/${company.state}`} />
      <Item label="Situação" value={company.status ? <StatusBadge status={company.status} /> : "—"} />
      <Item label="Funcionários ativos" value={`${company.activeEmployees} de ${company.maxActiveEmployees ?? "—"}`} />
      <Item label="Cadastrada em" value={formatDate(company.createdAt)} />
    </dl>
  );
}
