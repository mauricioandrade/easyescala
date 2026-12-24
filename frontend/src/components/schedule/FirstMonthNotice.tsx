import { monthLabel, shiftMonth } from "@/utils/scheduleMonth";

export function FirstMonthNotice({ month }: { month: string }) {
  return (
    <p className="text-sm">
      Não há escala de {monthLabel(shiftMonth(month, -1))} neste setor. Descanso, dias seguidos e domingos foram
      conferidos só com os dias deste mês.
    </p>
  );
}
