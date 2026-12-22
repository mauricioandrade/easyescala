import type { FieldErrors, UseFormRegister } from "react-hook-form";
import type { DepartmentOption } from "@/types/structure";
import type { NewEmployeeValues } from "@/utils/employeeRules";
import { CheckboxField } from "../CheckboxField";
import { SelectField } from "../SelectField";

type NewEmployeeFieldsProps = {
  departments: DepartmentOption[];
  register: UseFormRegister<NewEmployeeValues>;
  errors: FieldErrors<NewEmployeeValues>;
  hasEmail: boolean;
};

function departmentOptions(departments: DepartmentOption[]) {
  const options = departments.map((department) => ({
    value: department.id, label: `${department.establishmentName} · ${department.name}`,
  }));
  return departments.length === 1 ? options : [{ value: "", label: "Escolha o setor" }, ...options];
}

export function NewEmployeeFields({ departments, register, errors, hasEmail }: NewEmployeeFieldsProps) {
  return (
    <>
      <SelectField id="employee-department" label="Setor" options={departmentOptions(departments)}
        registration={register("departmentId")} error={errors.departmentId?.message} />
      <CheckboxField id="employee-send-invitation" label="Enviar convite de acesso ao app" disabled={!hasEmail}
        registration={register("sendInvitation")}
        hint={hasEmail ? "O funcionário recebe um link por e-mail." : "Informe o e-mail para enviar o convite."} />
    </>
  );
}
