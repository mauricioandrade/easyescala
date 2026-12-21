import { Link } from "react-router";
import { usePlatformCompanies } from "@/hooks/usePlatformCompanies";
import type { CompanyFilter } from "@/types/platform";
import { ROUTES } from "@/utils/sessionRoutes";
import { DataTable } from "../DataTable";
import { Pagination } from "../Pagination";
import { QueryState } from "../QueryState";
import { COMPANY_COLUMNS } from "./companyColumns";

type CompanyTableProps = {
  filter: CompanyFilter;
  hasFilter: boolean;
  onPageChange: (page: number) => void;
};

export function CompanyTable({ filter, hasFilter, onPageChange }: CompanyTableProps) {
  const companies = usePlatformCompanies(filter);
  const empty = hasFilter
    ? "Nenhuma empresa encontrada com esse filtro."
    : <Link to={ROUTES.platformNewCompany} className="underline underline-offset-4">Cadastrar a primeira empresa</Link>;
  return (
    <QueryState isPending={companies.isPending} error={companies.error} isEmpty={companies.data?.content.length === 0}
      emptyMessage={empty} onRetry={() => void companies.refetch()}>
      <DataTable caption="Empresas cadastradas" columns={COMPANY_COLUMNS} rows={companies.data?.content ?? []}
        getRowId={(company) => company.id} />
      <Pagination page={filter.page} totalPages={companies.data?.totalPages ?? 0} onPageChange={onPageChange} />
    </QueryState>
  );
}
