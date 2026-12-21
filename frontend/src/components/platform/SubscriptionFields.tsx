import type { FieldErrors, UseFormRegister } from "react-hook-form";
import { STATUS_OPTIONS } from "@/utils/subscriptionOptions";
import type { SubscriptionValues } from "@/utils/subscriptionRules";
import { SelectField } from "../SelectField";
import { TextAreaField } from "../TextAreaField";
import { TextField } from "../TextField";

type SubscriptionFieldsProps = {
  register: UseFormRegister<SubscriptionValues>;
  errors: FieldErrors<SubscriptionValues>;
};

export function SubscriptionFields({ register, errors }: SubscriptionFieldsProps) {
  return (
    <div className="grid gap-4 sm:grid-cols-2">
      <TextField id="subscription-plan" label="Plano" autoComplete="off" registration={register("plan")}
        error={errors.plan?.message} />
      <TextField id="subscription-limit" label="Limite de funcionários ativos" type="number" inputMode="numeric"
        registration={register("maxActiveEmployees", { valueAsNumber: true })}
        error={errors.maxActiveEmployees?.message} />
      <TextField id="subscription-trial-end" label="Fim do teste" type="date" registration={register("trialEndsOn")}
        error={errors.trialEndsOn?.message} />
      <SelectField id="subscription-status" label="Situação" options={STATUS_OPTIONS}
        registration={register("status")} />
      <div className="sm:col-span-2">
        <TextAreaField id="subscription-note" label="Observação" hint="Obrigatória: fica no histórico da assinatura."
          registration={register("note")} error={errors.note?.message} />
      </div>
    </div>
  );
}
