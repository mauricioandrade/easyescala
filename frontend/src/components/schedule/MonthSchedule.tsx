import { useSchedule } from "@/hooks/useSchedule";
import { ApiError } from "@/types/apiError";
import type { ScheduleRef } from "@/types/scheduleGrid";
import { QueryState } from "../QueryState";
import { GenerateDraft } from "./GenerateDraft";
import { ScheduleBoard } from "./ScheduleBoard";

export function MonthSchedule({ departmentId, month }: ScheduleRef) {
  const schedule = useSchedule({ departmentId, month });
  const isMissing = schedule.error instanceof ApiError && schedule.error.hasType("schedule-not-generated");
  if (isMissing) return <GenerateDraft departmentId={departmentId} month={month} />;
  return (
    <QueryState isPending={schedule.isPending} error={schedule.error} isEmpty={schedule.data?.data.rows.length === 0}
      emptyMessage="Ninguém está neste setor neste mês. Cadastre ou transfira funcionários para montar a escala."
      onRetry={() => void schedule.refetch()}>
      {schedule.data && <ScheduleBoard grid={schedule.data.data} />}
    </QueryState>
  );
}
