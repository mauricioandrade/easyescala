import { CompanyDataFields } from "@/components/platform/CompanyDataFields";
import { FirstAdminFields } from "@/components/platform/FirstAdminFields";
import { TrialFields } from "@/components/platform/TrialFields";
import { FormAlert } from "@/components/FormAlert";
import { SubmitButton } from "@/components/SubmitButton";
import { useCreateCompanyForm } from "@/hooks/useCreateCompanyForm";

export function PlatformCompanyCreateView() {
  const { register, cnpjRegistration, errors, onSubmit, isPending, serverError } = useCreateCompanyForm();
  return (
    <section className="grid max-w-3xl gap-6">
      <div className="grid gap-1">
        <h1 className="text-2xl font-semibold">Cadastrar empresa</h1>
        <p className="text-sm text-muted-foreground">
          A empresa começa em teste grátis e o primeiro admin recebe um convite por e-mail.
        </p>
      </div>
      <form noValidate onSubmit={onSubmit} className="grid gap-6">
        <FormAlert message={serverError} />
        <CompanyDataFields register={register} cnpjRegistration={cnpjRegistration} errors={errors} />
        <TrialFields register={register} errors={errors} />
        <FirstAdminFields register={register} errors={errors} />
        <div><SubmitButton label="Cadastrar empresa" pendingLabel="Cadastrando…" isPending={isPending} /></div>
      </form>
    </section>
  );
}
