import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import type { Member } from "@/types/admin";
import { errorMessage } from "@/utils/apiErrors";
import { managerDepartmentsSchema, type ManagerDepartmentsValues } from "@/utils/managerRules";
import type { FormState } from "./formState";
import { useUpdateManagerDepartments } from "./useManagers";

function defaultsOf(manager: Member): ManagerDepartmentsValues {
  return { departmentIds: (manager.departments ?? []).map((department) => department.id) };
}

export function useManagerDepartments(
  manager: Member,
  onDone: () => void,
): FormState<ManagerDepartmentsValues> & { reset: () => void } {
  const form = useForm<ManagerDepartmentsValues>({
    resolver: zodResolver(managerDepartmentsSchema), defaultValues: defaultsOf(manager),
  });
  const update = useUpdateManagerDepartments();
  const onSubmit = form.handleSubmit((values) => update.mutate({ id: manager.id, ...values }, {
    onSuccess: () => {
      toast.success(`Setores de ${manager.name} atualizados.`);
      onDone();
    },
  }));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: update.isPending,
    serverError: update.error ? errorMessage(update.error) : undefined,
    reset: () => {
      form.reset(defaultsOf(manager));
      update.reset();
    },
  };
}
