import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import type { ViolationGroup } from "@/utils/violationMessages";
import { errorMessage } from "@/utils/apiErrors";
import { applyValidationErrors, hasValidationErrors } from "@/utils/fieldErrors";
import { KNOWN_WARNING_FIELDS, knownWarningSchema, type KnownWarningValues } from "@/utils/knownWarningRules";
import type { CommandFormState } from "./useEmployeeCommandForm";
import { useCreateKnownWarning } from "./useKnownWarnings";

export function useKnownWarningForm(group: ViolationGroup, onDone: () => void): CommandFormState<KnownWarningValues> {
  const defaultValues = { employeeIds: group.employeeIds, reason: "" };
  const form = useForm<KnownWarningValues>({ resolver: zodResolver(knownWarningSchema), defaultValues });
  const create = useCreateKnownWarning();
  const onSubmit = form.handleSubmit((values) => create.mutate({ ruleCode: group.code, ...values }, {
    onSuccess: onDone,
    onError: (error) => applyValidationErrors(error, form.setError, KNOWN_WARNING_FIELDS),
  }));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: create.isPending,
    serverError: create.error && !hasValidationErrors(create.error, KNOWN_WARNING_FIELDS)
      ? errorMessage(create.error) : undefined,
    reset: () => {
      form.reset(defaultValues);
      create.reset();
    },
  };
}
