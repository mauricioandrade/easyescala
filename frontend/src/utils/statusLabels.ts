export type StatusTone = "positive" | "neutral" | "warning" | "negative";

type StatusInfo = { label: string; tone: StatusTone };

const STATUSES: Record<string, StatusInfo> = {
  ACTIVE: { label: "Ativo", tone: "positive" },
  INACTIVE: { label: "Inativo", tone: "neutral" },
  PENDING: { label: "Pendente", tone: "warning" },
  ACCEPTED: { label: "Aceito", tone: "positive" },
  EXPIRED: { label: "Expirado", tone: "neutral" },
  REVOKED: { label: "Cancelado", tone: "neutral" },
  TRIAL: { label: "Em teste", tone: "warning" },
  PAST_DUE: { label: "Em atraso", tone: "negative" },
  SUSPENDED: { label: "Suspensa", tone: "negative" },
  CANCELLED: { label: "Cancelada", tone: "negative" },
  FUTURE_ADMISSION: { label: "Admissão futura", tone: "warning" },
  DISMISSED: { label: "Desligado", tone: "neutral" },
};

export function statusInfo(status: string): StatusInfo {
  return STATUSES[status] ?? { label: status, tone: "neutral" };
}
