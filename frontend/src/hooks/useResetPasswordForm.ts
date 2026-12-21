import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { errorMessage, isNotFound, messageForType } from "@/utils/apiErrors";
import { applyServerFieldErrors, type ServerFieldRule } from "@/utils/formErrors";
import { newPasswordFormSchema, type NewPasswordValues, WEAK_PASSWORD_TYPE } from "@/utils/passwordRules";
import type { FormState } from "./formState";
import { useResetPassword } from "./usePasswordReset";

type ResetFormState = FormState<NewPasswordValues> & { isDone: boolean; isLinkInvalid: boolean };

const WEAK_PASSWORD_RULE: ServerFieldRule<NewPasswordValues>[] = [{ type: WEAK_PASSWORD_TYPE, field: "newPassword" }];

export function useResetPasswordForm(token: string): ResetFormState {
  const form = useForm<NewPasswordValues>({
    resolver: zodResolver(newPasswordFormSchema),
    defaultValues: { newPassword: "", confirmPassword: "" },
  });
  const reset = useResetPassword(token);
  const onSubmit = form.handleSubmit((values) =>
    reset.mutate(values.newPassword, {
      onError: (error) => applyServerFieldErrors(error, form.setError, WEAK_PASSWORD_RULE),
    }),
  );
  const isLinkInvalid = isNotFound(reset.error);
  const isFieldError = messageForType(reset.error, WEAK_PASSWORD_TYPE) !== undefined;
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: reset.isPending,
    isDone: reset.isSuccess,
    isLinkInvalid,
    serverError: reset.error && !isLinkInvalid && !isFieldError ? errorMessage(reset.error) : undefined,
  };
}
