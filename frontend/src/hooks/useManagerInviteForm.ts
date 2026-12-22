import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import { errorMessage, messageForType } from "@/utils/apiErrors";
import { applyValidationErrors, hasValidationErrors } from "@/utils/fieldErrors";
import { applyServerFieldErrors } from "@/utils/formErrors";
import { MANAGER_INVITE_FIELDS, managerInviteSchema, type ManagerInviteValues } from "@/utils/managerRules";
import type { FormState } from "./formState";
import { useCreateInvitation } from "./useInvitations";

const DEFAULTS: ManagerInviteValues = { name: "", email: "", departmentIds: [] };
const SERVER_RULES = [
  { type: "already-member", field: "email" },
  { type: "invitation-pending", field: "email" },
  { type: "manager-without-departments", field: "departmentIds" },
] as const;

function isFieldProblem(error: Error): boolean {
  return SERVER_RULES.some((rule) => messageForType(error, rule.type))
    || hasValidationErrors(error, MANAGER_INVITE_FIELDS);
}

export function useManagerInviteForm(onDone: () => void): FormState<ManagerInviteValues> & { reset: () => void } {
  const form = useForm<ManagerInviteValues>({ resolver: zodResolver(managerInviteSchema), defaultValues: DEFAULTS });
  const create = useCreateInvitation();
  const onSubmit = form.handleSubmit((values) => create.mutate({ ...values, role: "MANAGER" }, {
    onSuccess: (invitation) => {
      toast.success(`Convite enviado para ${invitation.email}.`);
      onDone();
    },
    onError: (error) => {
      if (!applyServerFieldErrors(error, form.setError, [...SERVER_RULES])) {
        applyValidationErrors(error, form.setError, MANAGER_INVITE_FIELDS);
      }
    },
  }));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: create.isPending,
    serverError: create.error && !isFieldProblem(create.error) ? errorMessage(create.error) : undefined,
    reset: () => {
      form.reset(DEFAULTS);
      create.reset();
    },
  };
}
