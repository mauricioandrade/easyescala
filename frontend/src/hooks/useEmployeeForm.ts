import { zodResolver } from "@hookform/resolvers/zod";
import type { BaseSyntheticEvent } from "react";
import { useForm, useWatch, type FieldErrors, type UseFormRegister, type UseFormRegisterReturn } from "react-hook-form";
import { useNavigate } from "react-router";
import { toast } from "sonner";
import type { Versioned } from "@/services/apiClient";
import type { EmployeeDetail } from "@/types/employee";
import {
  employeeSchema, employeeValuesOf, type EmployeeValues, newEmployeeDefaults, newEmployeeSchema,
  type NewEmployeeValues, toEmployeeInput,
} from "@/utils/employeeRules";
import { formatCpf } from "@/utils/formatCpf";
import { employeePath } from "@/utils/sessionRoutes";
import { dismissedEmployeeId, employeeServerError, showEmployeeErrors } from "./employeeFormErrors";
import { useCreateEmployee, useUpdateEmployee } from "./useEmployees";

export type EmployeeFormState<T extends EmployeeValues> = {
  register: UseFormRegister<T>;
  errors: FieldErrors<T>;
  cpfRegistration: UseFormRegisterReturn;
  onSubmit: (event?: BaseSyntheticEvent) => Promise<void>;
  isPending: boolean;
  serverError?: string;
  dismissedEmployeeId?: string;
};

type CpfEvent = { target: { value: string } };

export function useCreateEmployeeForm(departmentIds: string[]): EmployeeFormState<NewEmployeeValues> & {
  hasEmail: boolean;
} {
  const form = useForm<NewEmployeeValues>({
    resolver: zodResolver(newEmployeeSchema), defaultValues: newEmployeeDefaults(departmentIds),
  });
  const email = useWatch({ control: form.control, name: "email" });
  const create = useCreateEmployee();
  const navigate = useNavigate();
  const onSubmit = form.handleSubmit((values) => create.mutate(
    { ...toEmployeeInput(values), departmentId: values.departmentId, sendInvitation: values.sendInvitation },
    {
      onSuccess: ({ data }) => {
        toast.success(`${data.name} foi cadastrado.`);
        void navigate(employeePath(data.id));
      },
      onError: (error) => showEmployeeErrors(error, form.setError),
    },
  ));
  return {
    register: form.register,
    errors: form.formState.errors,
    cpfRegistration: form.register("cpf", {
      onChange: (event: CpfEvent) => form.setValue("cpf", formatCpf(event.target.value)),
    }),
    onSubmit,
    isPending: create.isPending,
    serverError: employeeServerError(create.error),
    dismissedEmployeeId: dismissedEmployeeId(create.error),
    hasEmail: email.trim() !== "",
  };
}

export function useEditEmployeeForm(employee: Versioned<EmployeeDetail>): EmployeeFormState<EmployeeValues> {
  const form = useForm<EmployeeValues>({
    resolver: zodResolver(employeeSchema), defaultValues: employeeValuesOf(employee.data),
  });
  const update = useUpdateEmployee();
  const navigate = useNavigate();
  const onSubmit = form.handleSubmit((values) => update.mutate(
    { id: employee.data.id, input: toEmployeeInput(values), etag: employee.etag ?? "" },
    {
      onSuccess: ({ data }) => {
        toast.success(`Dados de ${data.name} salvos.`);
        void navigate(employeePath(data.id));
      },
      onError: (error) => showEmployeeErrors(error, form.setError),
    },
  ));
  return {
    register: form.register,
    errors: form.formState.errors,
    cpfRegistration: form.register("cpf", {
      onChange: (event: CpfEvent) => form.setValue("cpf", formatCpf(event.target.value)),
    }),
    onSubmit,
    isPending: update.isPending,
    serverError: employeeServerError(update.error),
    dismissedEmployeeId: dismissedEmployeeId(update.error),
  };
}
