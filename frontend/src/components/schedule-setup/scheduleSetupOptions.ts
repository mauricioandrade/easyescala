import type { SelectOption } from "@/components/SelectField";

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
