import { Button } from "@/components/ui/button";
import type { Holiday } from "@/types/schedule";
import { formatDate } from "@/utils/formatDate";
import { HOLIDAY_SCOPE_LABELS } from "@/utils/holidayRules";
import { type Column, DataTable } from "../DataTable";

type HolidayTableProps = { holidays: Holiday[]; onRemove: (holiday: Holiday) => void };

function columns(onRemove: (holiday: Holiday) => void): Column<Holiday>[] {
  return [
    { key: "date", header: "Data", render: (holiday) => (
      <span className="tabular-nums">{formatDate(holiday.date)}</span>
    ) },
    { key: "name", header: "Nome", render: (holiday) => holiday.name },
    { key: "scope", header: "Tipo", render: (holiday) => HOLIDAY_SCOPE_LABELS[holiday.scope] },
    { key: "actions", header: "Ações", render: (holiday) => holiday.id && (
      <Button variant="outline" size="sm" aria-label={`Remover feriado ${holiday.name}`}
        onClick={() => onRemove(holiday)}>
        Remover
      </Button>
    ) },
  ];
}

export function HolidayTable({ holidays, onRemove }: HolidayTableProps) {
  return (
    <DataTable caption="Feriados" columns={columns(onRemove)} rows={holidays}
      getRowId={(holiday) => holiday.id ?? `national-${holiday.date}`} />
  );
}
