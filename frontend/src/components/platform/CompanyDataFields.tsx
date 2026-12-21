import type { FieldErrors, UseFormRegister, UseFormRegisterReturn } from "react-hook-form";
import type { CompanyValues } from "@/utils/companyRules";
import { TextField } from "../TextField";

type CompanyDataFieldsProps = {
  register: UseFormRegister<CompanyValues>;
  cnpjRegistration: UseFormRegisterReturn;
  errors: FieldErrors<CompanyValues>;
};

export function CompanyDataFields({ register, cnpjRegistration, errors }: CompanyDataFieldsProps) {
  return (
    <fieldset className="grid gap-4 sm:grid-cols-2">
      <legend className="mb-2 font-medium">Empresa</legend>
      <TextField id="company-cnpj" label="CNPJ" autoComplete="off" registration={cnpjRegistration}
        error={errors.cnpj?.message} />
      <TextField id="company-legal-name" label="Razão social" autoComplete="organization"
        registration={register("legalName")} error={errors.legalName?.message} />
      <TextField id="company-trade-name" label="Nome fantasia (opcional)" autoComplete="off"
        registration={register("tradeName")} error={errors.tradeName?.message} />
      <TextField id="company-state" label="UF" autoComplete="address-level1" registration={register("state")}
        error={errors.state?.message} />
      <TextField id="company-city" label="Município" autoComplete="address-level2" registration={register("city")}
        error={errors.city?.message} />
    </fieldset>
  );
}
