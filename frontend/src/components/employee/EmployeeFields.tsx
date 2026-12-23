import type { FieldErrors, UseFormRegister, UseFormRegisterReturn } from "react-hook-form";
import type { EmployeeValues } from "@/utils/employeeRules";
import { CheckboxField } from "../CheckboxField";
import { TextField } from "../TextField";
import { CpfField } from "./CpfField";
import { JobTitleField } from "./JobTitleField";

type EmployeeFieldsProps = {
  register: UseFormRegister<EmployeeValues>;
  errors: FieldErrors<EmployeeValues>;
  cpfRegistration: UseFormRegisterReturn;
};

export function EmployeeFields({ register, errors, cpfRegistration }: EmployeeFieldsProps) {
  return (
    <>
      <TextField id="employee-name" label="Nome" registration={register("name")} error={errors.name?.message} />
      <CpfField id="employee-cpf" registration={cpfRegistration} error={errors.cpf?.message} />
      <TextField id="employee-email" label="E-mail (opcional)" type="email" autoComplete="off"
        registration={register("email")} error={errors.email?.message} />
      <JobTitleField id="employee-job-title" registration={register("jobTitle")} error={errors.jobTitle?.message} />
      <TextField id="employee-admission" label="Data de admissão" type="date" registration={register("admissionDate")}
        error={errors.admissionDate?.message} />
      <TextField id="employee-hours" label="Jornada contratual (horas por semana)" inputMode="numeric"
        registration={register("weeklyContractHours")} error={errors.weeklyContractHours?.message} />
      <CheckboxField id="employee-unhealthy" label="Trabalho insalubre" registration={register("unhealthy")} />
      <CheckboxField id="employee-hypersufficient" label="Hipersuficiente" registration={register("hypersufficient")}
        hint="Diploma de nível superior e salário de pelo menos duas vezes o teto do INSS." />
    </>
  );
}
