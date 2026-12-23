import { useHolidayRemoval } from "@/hooks/useHolidayRemoval";
import { useHolidays } from "@/hooks/useHolidays";
import type { Holiday } from "@/types/schedule";
import { formatDate } from "@/utils/formatDate";
import { ConfirmDialog } from "../ConfirmDialog";
import { ProblemAlert } from "../ProblemAlert";
import { QueryState } from "../QueryState";
import { HolidayTable } from "./HolidayTable";

function removalContent(holiday: Holiday | null) {
  return {
    title: "Remover feriado?",
    description: holiday ? `${holiday.name}, em ${formatDate(holiday.date)}, deixa de valer nesta unidade.` : "",
    confirmLabel: "Remover",
  };
}

export function HolidayList({ establishmentId, year }: { establishmentId: string; year: number }) {
  const holidays = useHolidays(establishmentId, year);
  const { confirm, remove, isPending, error } = useHolidayRemoval();
  return (
    <div className="grid gap-4">
      {error && <ProblemAlert error={error} />}
      <QueryState isPending={holidays.isPending} error={holidays.error} isEmpty={holidays.data?.length === 0}
        emptyMessage="Nenhum feriado neste ano." onRetry={() => void holidays.refetch()}>
        <HolidayTable holidays={holidays.data ?? []} onRemove={confirm.ask} />
      </QueryState>
      <ConfirmDialog open={confirm.target !== null} content={removalContent(confirm.target)} isPending={isPending}
        onConfirm={remove} onClose={confirm.close} />
    </div>
  );
}
