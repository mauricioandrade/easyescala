import { z } from "zod";
import type { SelectOption } from "@/components/SelectField";
import type { HolidayScope } from "@/types/schedule";

export const HOLIDAY_SCOPE_LABELS: Record<HolidayScope, string> = {
  NATIONAL: "Nacional", STATE: "Estadual", MUNICIPAL: "Municipal",
};

export const LOCAL_SCOPE_OPTIONS: SelectOption[] = [
  { value: "MUNICIPAL", label: HOLIDAY_SCOPE_LABELS.MUNICIPAL },
  { value: "STATE", label: HOLIDAY_SCOPE_LABELS.STATE },
];

export const holidaySchema = z.object({
  date: z.string().min(1, "Informe a data."),
  name: z.string().trim().min(1, "Informe o nome.").max(80, "Use até 80 caracteres."),
  scope: z.enum(["MUNICIPAL", "STATE"]),
});

export type HolidayValues = z.infer<typeof holidaySchema>;

export const HOLIDAY_FIELDS = ["date", "name", "scope"] as const;

export const HOLIDAY_DEFAULTS: HolidayValues = { date: "", name: "", scope: "MUNICIPAL" };

export function holidayYearOptions(currentYear: number): SelectOption[] {
  return [currentYear - 1, currentYear, currentYear + 1, currentYear + 2]
    .map((year) => ({ value: String(year), label: String(year) }));
}
