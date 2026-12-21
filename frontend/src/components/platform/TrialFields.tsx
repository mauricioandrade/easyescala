import type { FieldErrors, UseFormRegister } from "react-hook-form";
import type { CompanyValues } from "@/utils/companyRules";
import { TextField } from "../TextField";

type TrialFieldsProps = {
  register: UseFormRegister<CompanyValues>;
  errors: FieldErrors<CompanyValues>;
};

export function TrialFields({ register, errors }: TrialFieldsProps) {
  return (
    <fieldset className="grid gap-4 sm:grid-cols-3">
      <legend className="mb-2 font-medium">Assinatura</legend>
      <TextField id="company-plan" label="Plano" autoComplete="off" registration={register("plan")}
        error={errors.plan?.message} />
      <TextField id="company-limit" label="Limite de funcionários ativos" type="number" inputMode="numeric"
        registration={register("maxActiveEmployees", { valueAsNumber: true })}
        error={errors.maxActiveEmployees?.message} />
      <TextField id="company-trial-days" label="Dias de teste" type="number" inputMode="numeric"
        registration={register("trialDays", { valueAsNumber: true })} error={errors.trialDays?.message} />
    </fieldset>
  );
}
