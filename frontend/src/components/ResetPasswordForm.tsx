import { Link } from "react-router";
import { useResetPasswordForm } from "@/hooks/useResetPasswordForm";
import { ROUTES } from "@/utils/sessionRoutes";
import { AuthCard } from "./AuthCard";
import { FormAlert } from "./FormAlert";
import { InvalidResetLink } from "./InvalidResetLink";
import { NewPasswordFields } from "./NewPasswordFields";
import { SubmitButton } from "./SubmitButton";

type ResetPasswordFormProps = {
  token: string;
};

export function ResetPasswordForm({ token }: ResetPasswordFormProps) {
  const { register, errors, onSubmit, isPending, isDone, isLinkInvalid, serverError } = useResetPasswordForm(token);
  if (isLinkInvalid) return <InvalidResetLink />;
  return (
    <AuthCard title="Criar nova senha">
      {isDone ? <FormAlert variant="default" message="Senha redefinida. Entre com a nova senha." /> : (
        <form noValidate onSubmit={onSubmit} className="grid gap-4">
          <FormAlert message={serverError} />
          <NewPasswordFields
            fields={{ newPassword: register("newPassword"), confirmPassword: register("confirmPassword") }}
            errors={{ newPassword: errors.newPassword?.message, confirmPassword: errors.confirmPassword?.message }} />
          <SubmitButton label="Salvar nova senha" pendingLabel="Salvando…" isPending={isPending} />
        </form>
      )}
      <Link to={ROUTES.login} className="text-sm text-primary underline-offset-4 hover:underline">Ir para o login</Link>
    </AuthCard>
  );
}
