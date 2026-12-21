import { z } from "zod";
import type { CompanyDetail } from "@/types/platform";
import { SUBSCRIPTION_STATUSES } from "./subscriptionOptions";

export const STALE_DATA =
  "Os dados desta empresa mudaram desde que você abriu a página. Recarregue para ver a versão atual.";

export const subscriptionSchema = z.object({
  plan: z.string().trim().min(1, "Informe o plano.").max(50, "Use até 50 caracteres."),
  maxActiveEmployees: z.number({ error: "Informe um número." }).int("Use um número inteiro.")
    .positive("Use um número maior que zero."),
  trialEndsOn: z.string(),
  status: z.enum(SUBSCRIPTION_STATUSES),
  note: z.string().trim().min(1, "Escreva o motivo da alteração.").max(500, "Use até 500 caracteres."),
});

export type SubscriptionValues = z.infer<typeof subscriptionSchema>;

export function subscriptionDefaults(company: CompanyDetail): SubscriptionValues {
  return {
    plan: company.plan ?? "",
    maxActiveEmployees: company.maxActiveEmployees ?? Number.NaN,
    trialEndsOn: company.trialEndsOn ?? "",
    status: company.status ?? "TRIAL",
    note: "",
  };
}
