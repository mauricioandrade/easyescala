import type { FieldChange } from "@/types/platform";
import { formatDate } from "./formatDate";
import { statusInfo } from "./statusLabels";

const FIELD_LABELS: Record<string, string> = {
  plan: "Plano",
  maxActiveEmployees: "Limite de funcionários",
  trialEndsOn: "Fim do teste",
  status: "Situação",
};

function display(field: string, value: unknown): string {
  if (value === null || value === undefined || value === "") return "—";
  if (field === "status") return statusInfo(String(value)).label;
  if (field === "trialEndsOn") return formatDate(String(value));
  return String(value);
}

export function describeChanges(changes: Record<string, FieldChange>): string[] {
  return Object.entries(changes).map(([field, change]) =>
    `${FIELD_LABELS[field] ?? field}: ${display(field, change.from)} → ${display(field, change.to)}`);
}
