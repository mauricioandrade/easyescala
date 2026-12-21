import { format, parseISO } from "date-fns";
import { ptBR } from "date-fns/locale";

export function formatDateTime(value: string | undefined): string {
  return value ? format(parseISO(value), "dd/MM/yyyy HH:mm", { locale: ptBR }) : "—";
}

export function formatDate(value: string | undefined): string {
  return value ? format(parseISO(value), "dd/MM/yyyy", { locale: ptBR }) : "—";
}
