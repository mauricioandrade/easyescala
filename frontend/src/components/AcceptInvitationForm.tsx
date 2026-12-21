import { useAcceptInvitationForm } from "@/hooks/useAcceptInvitationForm";
import type { InvitationPreview } from "@/types/invitation";
import { ExistingAccountLogin } from "./ExistingAccountLogin";
import { FormAlert } from "./FormAlert";
import { InvitationUnavailable } from "./InvitationUnavailable";
import { NewPasswordFields } from "./NewPasswordFields";
import { SubmitButton } from "./SubmitButton";
import { TermsCheckbox } from "./TermsCheckbox";

type AcceptInvitationFormProps = {
  token: string;
  preview: InvitationPreview;
  returnTo: string;
};

export function AcceptInvitationForm({ token, preview, returnTo }: AcceptInvitationFormProps) {
  const { register, errors, onSubmit, isPending, outcome, serverError } = useAcceptInvitationForm(token, preview);
  if (outcome === "invalid" || outcome === "expired") return <InvitationUnavailable reason={outcome} />;
  if (outcome === "login-required") return <ExistingAccountLogin returnTo={returnTo} />;
  return (
    <form noValidate onSubmit={onSubmit} className="grid gap-4">
      <FormAlert message={serverError} />
      {!preview.existingAccount && (
        <NewPasswordFields
          fields={{ newPassword: register("newPassword"), confirmPassword: register("confirmPassword") }}
          errors={{ newPassword: errors.newPassword?.message, confirmPassword: errors.confirmPassword?.message }} />
      )}
      <TermsCheckbox registration={register("acceptTerms")} error={errors.acceptTerms?.message}
        versions={{ terms: preview.termsVersion, privacy: preview.privacyVersion }} />
      <SubmitButton label={preview.existingAccount ? "Aceitar convite" : "Criar conta e entrar"}
        pendingLabel="Enviando…" isPending={isPending} />
    </form>
  );
}
