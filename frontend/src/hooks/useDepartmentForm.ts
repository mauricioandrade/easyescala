import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import type { Department } from "@/types/structure";
import { departmentSchema, type DepartmentValues } from "@/utils/structureRules";
import type { FormState } from "./formState";
import { showStructureErrors, structureServerError } from "./structureFormErrors";
import { useSaveDepartment } from "./useEstablishments";

const ERRORS = { nameTakenType: "department-name-taken", fields: ["name"] as const };

export type DepartmentTarget = { establishmentId: string; department?: Department };

export function useDepartmentForm(
  target: DepartmentTarget,
  onDone: () => void,
): FormState<DepartmentValues> & { reset: () => void } {
  const defaults = { name: target.department?.name ?? "" };
  const form = useForm<DepartmentValues>({ resolver: zodResolver(departmentSchema), defaultValues: defaults });
  const save = useSaveDepartment();
  const onSubmit = form.handleSubmit((values) => save.mutate(
    { id: target.department?.id, department: { establishmentId: target.establishmentId, name: values.name } },
    {
      onSuccess: (saved) => {
        toast.success(target.department ? `Setor renomeado para ${saved.name}.` : `${saved.name} foi criado.`);
        onDone();
      },
      onError: (error) => showStructureErrors(error, form.setError, ERRORS),
    },
  ));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: save.isPending,
    serverError: structureServerError(save.error, ERRORS),
    reset: () => {
      form.reset(defaults);
      save.reset();
    },
  };
}
