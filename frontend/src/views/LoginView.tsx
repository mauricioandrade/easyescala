import { Link } from "react-router";
import { AuthCard } from "@/components/AuthCard";
import { FormAlert } from "@/components/FormAlert";
import { PasswordField } from "@/components/PasswordField";
import { SubmitButton } from "@/components/SubmitButton";
import { TextField } from "@/components/TextField";
import { useLoginForm } from "@/hooks/useLoginForm";
import { ROUTES } from "@/utils/sessionRoutes";

export function LoginView() {
  const { register, errors, onSubmit, isPending, serverError } = useLoginForm();
  return (
    <AuthCard title="Entrar" description="Use o e-mail e a senha da sua conta.">
      <form noValidate onSubmit={onSubmit} className="grid gap-4">
        <FormAlert message={serverError} />
        <TextField id="email" label="E-mail" type="email" autoComplete="email" registration={register("email")}
          error={errors.email?.message} />
        <PasswordField id="password" label="Senha" autoComplete="current-password" registration={register("password")}
          error={errors.password?.message} />
        <SubmitButton label="Entrar" pendingLabel="Entrando…" isPending={isPending} />
      </form>
      <Link to={ROUTES.forgotPassword} className="text-sm text-primary underline-offset-4 hover:underline">
        Esqueci minha senha
      </Link>
    </AuthCard>
  );
}
