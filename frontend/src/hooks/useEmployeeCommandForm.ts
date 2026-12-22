import { zodResolver } from "@hookform/resolvers/zod";
import { useForm, type DefaultValues, type FieldValues } from "react-hook-form";
import { toast } from "sonner";
import type { z } from "zod";
import type { Versioned } from "@/services/apiClient";
import type { EmployeeDetail } from "@/types/employee";
import { errorMessage } from "@/utils/apiErrors";
import type { FormState } from "./formState";
import { useEmployeeMutation } from "./useEmployees";

export type CommandFormConfig<T extends FieldValues> = {
  schema: z.ZodType<T, T>;
  defaults: DefaultValues<T>;
  send: (values: T) => Promise<Versioned<EmployeeDetail>>;
  success: string;
};

export type CommandFormState<T extends FieldValues> = FormState<T> & { reset: () => void };

export function useEmployeeCommandForm<T extends FieldValues>(
  config: CommandFormConfig<T>,
  onDone: () => void,
): CommandFormState<T> {
  const form = useForm<T>({ resolver: zodResolver(config.schema), defaultValues: config.defaults });
  const mutation = useEmployeeMutation(config.send);
  const onSubmit = form.handleSubmit((values) => mutation.mutate(values, {
    onSuccess: () => {
      toast.success(config.success);
      onDone();
    },
  }));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: mutation.isPending,
    serverError: mutation.error ? errorMessage(mutation.error) : undefined,
    reset: () => {
      form.reset(config.defaults);
      mutation.reset();
    },
  };
}
