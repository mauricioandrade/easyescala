import { useGenerateSchedule } from "@/hooks/useSchedule";
import type { ScheduleRef } from "@/types/scheduleGrid";
import { monthLabel } from "@/utils/scheduleMonth";
import { Button } from "@/components/ui/button";
import { ProblemAlert } from "../ProblemAlert";

export function GenerateDraft({ departmentId, month }: ScheduleRef) {
  const generate = useGenerateSchedule({ departmentId, month });
  return (
    <div className="grid max-w-xl justify-items-start gap-3 rounded-lg border bg-background p-6">
      <h2 className="font-medium">A escala de {monthLabel(month)} ainda não foi gerada</h2>
      <p className="text-sm text-muted-foreground">
        O rascunho é montado com o padrão de cada funcionário. Depois você ajusta o que precisar.
      </p>
      {generate.error && <ProblemAlert error={generate.error} title="Não foi possível gerar" />}
      <Button type="button" disabled={generate.isPending} onClick={() => generate.mutate()}>
        {generate.isPending ? "Gerando…" : "Gerar rascunho"}
      </Button>
    </div>
  );
}
