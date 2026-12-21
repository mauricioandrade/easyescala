import { Button } from "@/components/ui/button";
import { useSubscriptionForm } from "@/hooks/useSubscriptionForm";
import type { VersionedCompany } from "@/types/platform";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { SubscriptionFields } from "./SubscriptionFields";

type SubscriptionFormProps = { companyId: string; versioned: VersionedCompany };

export function SubscriptionForm({ companyId, versioned }: SubscriptionFormProps) {
  const { register, errors, onSubmit, isPending, serverError, isStale, reload } =
    useSubscriptionForm(companyId, versioned);
  return (
    <section aria-labelledby="subscription-title" className="grid gap-4 rounded-xl border p-4">
      <h2 id="subscription-title" className="text-lg font-semibold">Assinatura</h2>
      <form noValidate onSubmit={onSubmit} className="grid gap-4">
        <FormAlert message={serverError} />
        {isStale && <Button type="button" variant="outline" className="w-fit" onClick={reload}>Recarregar</Button>}
        <SubscriptionFields register={register} errors={errors} />
        <div className="w-fit">
          <SubmitButton label="Salvar assinatura" pendingLabel="Salvando…" isPending={isPending} />
        </div>
      </form>
    </section>
  );
}
