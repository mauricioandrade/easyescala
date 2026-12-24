import type { HolidayQueue } from "@/types/scheduleGrid";

export function HolidayOrder({ order }: { order: HolidayQueue["order"] }) {
  return (
    <ol aria-label="Ordem da fila" className="grid list-decimal gap-1 pl-6">
      {order.map(({ employeeId, name, workedInYear, workedLast }) => (
        <li key={employeeId}>
          <span className="font-medium">{name}</span>{" "}
          <span className="text-muted-foreground">
            ({workedInYear === 1 ? "1 feriado no ano" : `${workedInYear} feriados no ano`}
            {workedLast && ", trabalhou o último"})
          </span>
        </li>
      ))}
    </ol>
  );
}
