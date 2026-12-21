import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { errorMessage } from "@/utils/apiErrors";
import { emailSchema } from "@/utils/passwordRules";
import type { FormState } from "./formState";
import { useRequestPasswordReset } from "./usePasswordReset";

const forgotSchema = z.object({ email: emailSchema });

type ForgotValues = z.infer<typeof forgotSchema>;

export function useForgotPasswordForm(): FormState<ForgotValues> & { isSent: boolean } {
  const form = useForm<ForgotValues>({ resolver: zodResolver(forgotSchema), defaultValues: { email: "" } });
  const request = useRequestPasswordReset();
  const onSubmit = form.handleSubmit((values) => request.mutate(values.email));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: request.isPending,
    isSent: request.isSuccess,
    serverError: request.error ? errorMessage(request.error) : undefined,
  };
}
