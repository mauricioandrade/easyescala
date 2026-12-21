import { AuthCard } from "@/components/AuthCard";
import { CompanyChoiceList } from "@/components/CompanyChoiceList";
import { LogoutButton } from "@/components/LogoutButton";
import { ProblemAlert } from "@/components/ProblemAlert";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { useSwitchCompany } from "@/hooks/useSwitchCompany";

export function SelectCompanyView() {
  const session = useAuthenticatedSession();
  const switchCompany = useSwitchCompany();
  const hasCompanies = session.memberships.length > 0;
  return (
    <AuthCard title="Escolha a empresa"
      description={hasCompanies ? "Você tem acesso a mais de uma empresa." : undefined}>
      {switchCompany.error && <ProblemAlert error={switchCompany.error} />}
      {hasCompanies ? (
        <CompanyChoiceList memberships={session.memberships} isPending={switchCompany.isPending}
          onChoose={(companyId) => switchCompany.mutate(companyId)} />
      ) : (
        <p className="text-sm text-muted-foreground">Você não tem acesso a nenhuma empresa no momento.</p>
      )}
      {switchCompany.isPending && <p role="status" className="text-sm text-muted-foreground">Abrindo a empresa…</p>}
      <div><LogoutButton /></div>
    </AuthCard>
  );
}
