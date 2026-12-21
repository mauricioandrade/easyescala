import type { FieldErrors, UseFormRegister } from "react-hook-form";
import type { CompanyValues } from "@/utils/companyRules";
import { TextField } from "../TextField";

type FirstAdminFieldsProps = {
  register: UseFormRegister<CompanyValues>;
  errors: FieldErrors<CompanyValues>;
};

export function FirstAdminFields({ register, errors }: FirstAdminFieldsProps) {
  return (
    <fieldset className="grid gap-4 sm:grid-cols-2">
      <legend className="mb-2 font-medium">Primeiro administrador</legend>
      <TextField id="admin-name" label="Nome do admin" autoComplete="off" registration={register("admin.name")}
        error={errors.admin?.name?.message} />
      <TextField id="admin-email" label="E-mail do admin" type="email" autoComplete="off"
        registration={register("admin.email")} error={errors.admin?.email?.message} />
    </fieldset>
  );
}
