import { MonthSchedule } from "@/components/schedule/MonthSchedule";
import { SchedulePicker } from "@/components/schedule/SchedulePicker";
import { QueryState } from "@/components/QueryState";
import { useDepartmentOptions } from "@/hooks/useDepartmentOptions";
import { useScheduleSelection } from "@/hooks/useScheduleSelection";

export function ScheduleView() {
  const departments = useDepartmentOptions();
  const selection = useScheduleSelection();
  const options = departments.data ?? [];
  const departmentId = selection.departmentId || (options.length === 1 ? (options[0]?.id ?? "") : "");
  return (
    <section className="grid min-w-0 gap-4">
      <h1 className="text-2xl font-semibold">Escala</h1>
      <QueryState isPending={departments.isPending} error={departments.error} isEmpty={options.length === 0}
        emptyMessage="Nenhum setor disponível para montar a escala." onRetry={() => void departments.refetch()}>
        <SchedulePicker departments={options} departmentId={departmentId} month={selection.month}
          onDepartmentChange={selection.selectDepartment} onMonthChange={selection.selectMonth} />
        {departmentId
          ? <MonthSchedule key={`${departmentId}-${selection.month}`} departmentId={departmentId}
            month={selection.month} />
          : <p className="py-6 text-sm text-muted-foreground">Escolha o setor para ver a escala.</p>}
      </QueryState>
    </section>
  );
}
