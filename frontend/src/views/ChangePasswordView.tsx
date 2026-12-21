import { FormAlert } from "@/components/FormAlert";
import { NewPasswordFields } from "@/components/NewPasswordFields";
import { PasswordField } from "@/components/PasswordField";
import { SubmitButton } from "@/components/SubmitButton";
import { useChangePasswordForm } from "@/hooks/useChangePasswordForm";

export const PASSWORD_CHANGED_MESSAGE = "Senha alterada. As suas outras sessões foram encerradas.";

export function ChangePasswordView() {
  const { register, errors, onSubmit, isPending, isDone, serverError } = useChangePasswordForm();
  return (
    <section className="mx-auto grid max-w-sm gap-4">
      <h1 className="text-2xl font-semibold">Trocar senha</h1>
      <FormAlert variant="default" message={isDone ? PASSWORD_CHANGED_MESSAGE : undefined} />
      <form noValidate onSubmit={onSubmit} className="grid gap-4">
        <FormAlert message={serverError} />
        <PasswordField id="currentPassword" label="Senha atual" autoComplete="current-password"
          registration={register("currentPassword")} error={errors.currentPassword?.message} />
        <NewPasswordFields
          fields={{ newPassword: register("newPassword"), confirmPassword: register("confirmPassword") }}
          errors={{ newPassword: errors.newPassword?.message, confirmPassword: errors.confirmPassword?.message }} />
        <SubmitButton label="Salvar nova senha" pendingLabel="Salvando…" isPending={isPending} />
      </form>
    </section>
  );
}
