import { Link } from "react-router";
import { CompanyFilterBar } from "@/components/platform/CompanyFilterBar";
import { CompanyTable } from "@/components/platform/CompanyTable";
import { buttonVariants } from "@/components/ui/button";
import { useCompanyFilters } from "@/hooks/useCompanyFilters";
import { ROUTES } from "@/utils/sessionRoutes";

export function PlatformCompanyListView() {
  const { filter, hasFilter, apply, goToPage } = useCompanyFilters();
  return (
    <section className="grid gap-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h1 className="text-2xl font-semibold">Empresas</h1>
        <Link to={ROUTES.platformNewCompany} className={buttonVariants()}>Cadastrar empresa</Link>
      </div>
      <CompanyFilterBar filter={filter} onApply={apply} />
      <CompanyTable filter={filter} hasFilter={hasFilter} onPageChange={goToPage} />
    </section>
  );
}
