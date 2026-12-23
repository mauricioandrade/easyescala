import { z } from "zod";
import type { EmployeeDetail, EmployeeInput } from "@/types/employee";
import { formatCpf, normalizeCpf } from "./formatCpf";

const CPF_LENGTH = 11;

export const employeeSchema = z.object({
  name: z.string().trim().min(1, "Informe o nome.").max(150, "Use até 150 caracteres."),
  cpf: z.string().refine((value) => normalizeCpf(value).length === CPF_LENGTH, "Informe os 11 dígitos do CPF."),
  email: z.union([z.literal(""), z.string().trim().email("Informe um e-mail válido.")]),
  jobTitle: z.string().trim().min(1, "Informe o cargo.").max(100, "Use até 100 caracteres."),
  admissionDate: z.string().min(1, "Informe a data de admissão."),
  weeklyContractHours: z.string().trim().regex(/^\d{1,3}([.,]\d{1,2})?$/, "Informe as horas por semana, como 44."),
  unhealthy: z.boolean(),
  hypersufficient: z.boolean(),
});

export const newEmployeeSchema = employeeSchema.extend({
  departmentId: z.string().min(1, "Escolha o setor."),
  sendInvitation: z.boolean(),
});

export type EmployeeValues = z.infer<typeof employeeSchema>;
export type NewEmployeeValues = z.infer<typeof newEmployeeSchema>;

export const EMPLOYEE_FIELDS = [
  "name", "cpf", "email", "jobTitle", "admissionDate", "weeklyContractHours", "departmentId",
] as const;

export function toEmployeeInput(values: EmployeeValues): EmployeeInput {
  return {
    ...values,
    cpf: normalizeCpf(values.cpf),
    email: values.email || undefined,
    weeklyContractHours: Number(values.weeklyContractHours.replace(",", ".")),
  };
}

export function employeeValuesOf(employee: EmployeeDetail): EmployeeValues {
  return {
    name: employee.name,
    cpf: formatCpf(employee.cpf),
    email: employee.email ?? "",
    jobTitle: employee.jobTitle,
    admissionDate: employee.admissionDate,
    weeklyContractHours: String(employee.weeklyContractHours),
    unhealthy: employee.unhealthy,
    hypersufficient: employee.hypersufficient,
  };
}

export function newEmployeeDefaults(departmentIds: string[]): NewEmployeeValues {
  return {
    name: "", cpf: "", email: "", jobTitle: "", admissionDate: "", weeklyContractHours: "",
    unhealthy: false, hypersufficient: false, sendInvitation: false,
    departmentId: departmentIds.length === 1 ? departmentIds[0] : "",
  };
}
