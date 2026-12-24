import type { RuleCode, Violation, ViolationFacts } from "@/types/scheduleGrid";
import { dateFact, hoursFact, momentFact, numberFact, periodFact } from "./violationFacts";

export type ViolationText = {
  title: string;
  rule: (facts: ViolationFacts) => string;
  found: (violation: Violation, shiftName: string) => string;
  risk?: string;
};

export type LegalRule = Exclude<RuleCode, "SHIFT_OVERLAP" | "OUTSIDE_EMPLOYMENT" | "WORK_ON_ABSENCE" | "COVERAGE"
  | "BREAK_COVERAGE">;

const EXTRA_HOURS_RISK = "as horas a mais podem ser cobradas como hora extra.";
const DOUBLE_REST_RISK = "o descanso que faltou pode ter de ser pago em dobro.";

export const LEGAL_TEXTS: Record<LegalRule, ViolationText> = {
  INTER_SHIFT_REST: {
    title: "Pouco descanso entre um turno e outro",
    rule: (facts) => `${hoursFact(facts, "requiredMinutes")} de descanso entre jornadas`,
    found: ({ facts }) =>
      `${hoursFact(facts, "restMinutes")} (${momentFact(facts, "previousEnd")} → ${momentFact(facts, "nextStart")})`,
    risk: "o descanso que faltou pode ser cobrado como hora extra.",
  },
  CONSECUTIVE_WORK_DAYS: {
    title: "Muitos dias seguidos de trabalho",
    rule: (facts) => `no máximo ${numberFact(facts, "maxWorkDays")} dias seguidos de trabalho`,
    found: ({ facts }) => `${numberFact(facts, "workDays")} dias seguidos (${periodFact(facts, "from", "to")})`,
    risk: DOUBLE_REST_RISK,
  },
  DAILY_HOURS: {
    title: "Jornada longa demais num dia",
    rule: (facts) => `no máximo ${hoursFact(facts, "limitMinutes")} de trabalho por dia, com as horas extras`,
    found: ({ facts, dates }) =>
      `${hoursFact(facts, "workedMinutes")} por dia, ${hoursFact(facts, "excessMinutes")} a mais (${daysLabel(dates)})`,
    risk: "multa e cobrança das horas a mais. Turnos longos costumam depender de acordo ou convenção coletiva.",
  },
  WEEKLY_REST: {
    title: "Poucas folgas na semana",
    rule: (facts) => `${numberFact(facts, "requiredRestDays")} dias de descanso por semana`,
    found: ({ facts }) =>
      `${numberFact(facts, "restDays")} na semana de ${periodFact(facts, "weekStart", "weekEnd")}`,
    risk: DOUBLE_REST_RISK,
  },
  WEEKLY_HOURS: {
    title: "Horas demais na semana",
    rule: (facts) => `no máximo ${hoursFact(facts, "limitMinutes")} por semana`,
    found: ({ facts }) => `${hoursFact(facts, "workedMinutes")}, ${hoursFact(facts, "excessMinutes")} a mais `
      + `(semana de ${periodFact(facts, "weekStart", "weekEnd")})`,
    risk: EXTRA_HOURS_RISK,
  },
  MONTHLY_AVERAGE: {
    title: "Média de horas do mês acima do limite",
    rule: (facts) => `média de até ${hoursFact(facts, "weeklyLimitMinutes")} por semana no mês`,
    found: ({ facts }) => `média de ${hoursFact(facts, "averageWeeklyMinutes")} por semana; `
      + `${hoursFact(facts, "excessMinutes")} a mais no mês`,
    risk: EXTRA_HOURS_RISK,
  },
  INTRA_SHIFT_BREAK: {
    title: "Intervalo do turno fora da regra",
    rule: (facts) => breakRule(facts),
    found: ({ facts, dates }) => `intervalo de ${hoursFact(facts, "breakMinutes")} numa jornada de `
      + `${hoursFact(facts, "workedMinutes")} (${daysLabel(dates)})`,
    risk: "o tempo de intervalo que faltou pode ser cobrado com adicional.",
  },
  SUNDAY_OFF: {
    title: "Muitos domingos seguidos de trabalho",
    rule: (facts) => `1 domingo de folga pelo menos a cada ${numberFact(facts, "maxWeeks")} semanas`,
    found: ({ facts, dates }) => `${numberFact(facts, "sundaysWorked")} domingos seguidos (${daysLabel(dates)})`,
    risk: "multa em caso de fiscalização.",
  },
  HOLIDAY_COMPENSATION: {
    title: "Feriado trabalhado sem folga na semana",
    rule: () => "1 folga na mesma semana para cada feriado trabalhado",
    found: ({ facts }) => `trabalha no feriado de ${dateFact(facts, "holiday")} e não tem folga de feriado marcada`,
    risk: "o feriado trabalhado pode ter de ser pago em dobro.",
  },
};

export function daysLabel(dates: string[]): string {
  const labels = dates.map((date) => dateFact({ date }, "date"));
  return labels.length > 3 ? `${labels.length} dias, de ${labels[0]} a ${labels.at(-1)}` : labels.join(", ");
}

function breakRule(facts: ViolationFacts): string {
  const minimum = hoursFact(facts, "minBreakMinutes");
  return "maxBreakMinutes" in facts ? `intervalo de ${minimum} a ${hoursFact(facts, "maxBreakMinutes")}`
    : `intervalo de pelo menos ${minimum}`;
}
