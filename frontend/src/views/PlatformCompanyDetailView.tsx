import { Link, useParams } from "react-router";
import { AdminInvitationCard } from "@/components/platform/AdminInvitationCard";
import { CompanyOverview } from "@/components/platform/CompanyOverview";
import { SubscriptionForm } from "@/components/platform/SubscriptionForm";
import { SubscriptionHistory } from "@/components/platform/SubscriptionHistory";
import { QueryState } from "@/components/QueryState";
import { usePlatformCompany } from "@/hooks/usePlatformCompany";
import { isNotFound } from "@/utils/apiErrors";
import { ROUTES } from "@/utils/sessionRoutes";

export function PlatformCompanyDetailView() {
  const { companyId = "" } = useParams();
  const query = usePlatformCompany(companyId);
  const versioned = query.data;
  return (
    <section className="grid gap-4">
      <Link to={ROUTES.platform} className="w-fit text-sm underline-offset-4 hover:underline">← Empresas</Link>
      <QueryState isPending={query.isPending} error={isNotFound(query.error) ? null : query.error}
        isEmpty={isNotFound(query.error)} emptyMessage="Empresa não encontrada." onRetry={() => void query.refetch()}>
        {versioned && <>
          <h1 className="text-2xl font-semibold">{versioned.company.tradeName ?? versioned.company.legalName}</h1>
          <CompanyOverview company={versioned.company} />
          <AdminInvitationCard companyId={companyId} invitation={versioned.company.firstAdminInvitation} />
          <SubscriptionForm key={versioned.etag} companyId={companyId} versioned={versioned} />
          <SubscriptionHistory companyId={companyId} />
        </>}
      </QueryState>
    </section>
  );
}
