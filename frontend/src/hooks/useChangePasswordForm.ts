import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { errorMessage, messageForType } from "@/utils/apiErrors";
import { applyServerFieldErrors, type ServerFieldRule } from "@/utils/formErrors";
import { changePasswordFormSchema, type ChangePasswordValues, WEAK_PASSWORD_TYPE } from "@/utils/passwordRules";
import type { FormState } from "./formState";
import { useChangePassword } from "./useChangePassword";

const EMPTY: ChangePasswordValues = { currentPassword: "", newPassword: "", confirmPassword: "" };
const FIELD_RULES: ServerFieldRule<ChangePasswordValues>[] = [
  { type: "wrong-current-password", field: "currentPassword" },
  { type: WEAK_PASSWORD_TYPE, field: "newPassword" },
];

export function useChangePasswordForm(): FormState<ChangePasswordValues> & { isDone: boolean } {
  const form = useForm<ChangePasswordValues>({ resolver: zodResolver(changePasswordFormSchema), defaultValues: EMPTY });
  const change = useChangePassword();
  const onSubmit = form.handleSubmit((values) =>
    change.mutate(
      { currentPassword: values.currentPassword, newPassword: values.newPassword },
      {
        onSuccess: () => form.reset(EMPTY),
        onError: (error) => applyServerFieldErrors(error, form.setError, FIELD_RULES),
      },
    ),
  );
  const isFieldError = FIELD_RULES.some((rule) => messageForType(change.error, rule.type) !== undefined);
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: change.isPending,
    isDone: change.isSuccess,
    serverError: change.error && !isFieldError ? errorMessage(change.error) : undefined,
  };
}
