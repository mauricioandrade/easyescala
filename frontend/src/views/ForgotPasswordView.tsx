import { Link } from "react-router";
import { AuthCard } from "@/components/AuthCard";
import { FormAlert } from "@/components/FormAlert";
import { SubmitButton } from "@/components/SubmitButton";
import { TextField } from "@/components/TextField";
import { useForgotPasswordForm } from "@/hooks/useForgotPasswordForm";
import { ROUTES } from "@/utils/sessionRoutes";

export const RESET_SENT_MESSAGE =
  "Se houver uma conta com esse e-mail, enviamos um link para redefinir a senha. O link vale por 1 hora.";

export function ForgotPasswordView() {
  const { register, errors, onSubmit, isPending, isSent, serverError } = useForgotPasswordForm();
  return (
    <AuthCard title="Esqueci minha senha" description="Informe o e-mail da sua conta para receber um link.">
      {isSent ? <FormAlert variant="default" message={RESET_SENT_MESSAGE} /> : (
        <form noValidate onSubmit={onSubmit} className="grid gap-4">
          <FormAlert message={serverError} />
          <TextField id="email" label="E-mail" type="email" autoComplete="email" registration={register("email")}
            error={errors.email?.message} />
          <SubmitButton label="Enviar link" pendingLabel="Enviando…" isPending={isPending} />
        </form>
      )}
      <Link to={ROUTES.login} className="text-sm text-primary underline-offset-4 hover:underline">
        Voltar para o login
      </Link>
    </AuthCard>
  );
}
