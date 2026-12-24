import type { SelectOption } from "@/components/SelectField";
import type { ArchiveStatus } from "@/types/structure";

export const WEEKDAY_OPTIONS: SelectOption[] = [
  { value: "MONDAY", label: "Segunda-feira" },
  { value: "TUESDAY", label: "Terça-feira" },
  { value: "WEDNESDAY", label: "Quarta-feira" },
  { value: "THURSDAY", label: "Quinta-feira" },
  { value: "FRIDAY", label: "Sexta-feira" },
  { value: "SATURDAY", label: "Sábado" },
  { value: "SUNDAY", label: "Domingo" },
];

export const COMMERCE_HINT = "No comércio, o aviso de domingo sem folga é grave a partir de 3 semanas seguidas.";

export const TWELVE_BY_THIRTY_SIX_HINT = "Na 12x36, o feriado trabalhado já é compensado e o domingo só gera atenção.";

export const EMPTY_PATTERNS: Record<ArchiveStatus, string> = {
  ACTIVE: "Nenhum padrão cadastrado. Cadastre os turnos e crie o primeiro, a partir de um modelo ou do zero.",
  ARCHIVED: "Nenhum padrão arquivado.",
};
