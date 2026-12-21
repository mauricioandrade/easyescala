import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useLocation, useNavigate } from "react-router";
import { z } from "zod";
import type { Session } from "@/types/session";
import { loginErrorMessage } from "@/utils/apiErrors";
import { emailSchema } from "@/utils/passwordRules";
import { homePathFor, ROUTES } from "@/utils/sessionRoutes";
import type { FormState } from "./formState";
import { useLogin } from "./useLogin";

const loginSchema = z.object({ email: emailSchema, password: z.string().min(1, "Informe a senha.") });

type LoginValues = z.infer<typeof loginSchema>;

function redirectTarget(state: unknown, session: Session): string {
  const from = typeof state === "object" && state !== null && "from" in state ? state.from : undefined;
  if (typeof from === "string" && from !== ROUTES.login) return from;
  return homePathFor(session);
}

export function useLoginForm(): FormState<LoginValues> {
  const form = useForm<LoginValues>({ resolver: zodResolver(loginSchema), defaultValues: { email: "", password: "" } });
  const login = useLogin();
  const navigate = useNavigate();
  const location = useLocation();
  const onSubmit = form.handleSubmit((values) =>
    login.mutate(values, {
      onSuccess: (session) => void navigate(redirectTarget(location.state, session), { replace: true }),
    }),
  );
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: login.isPending,
    serverError: login.error ? loginErrorMessage(login.error) : undefined,
  };
}
