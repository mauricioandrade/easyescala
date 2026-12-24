import { describe, expect, it } from "vitest";
import { scheduleGrid, shortRest } from "@/test/fixtures/scheduleGrid";
import type { RuleCode, Violation } from "@/types/scheduleGrid";
import { groupViolations } from "./violationMessages";

const HOURS = { workedMinutes: 2700, limitMinutes: 2520, excessMinutes: 180 };
const WEEK = { weekStart: "2027-02-01", weekEnd: "2027-02-07" };

const EXPECTED: Record<RuleCode, { facts: Violation["facts"]; found: string }> = {
  INTER_SHIFT_REST: { facts: shortRest().facts, found: "Ana: 9 h (sáb 21:00 → dom 06:00)" },
  CONSECUTIVE_WORK_DAYS: { facts: { workDays: 7, maxWorkDays: 6, from: "2027-02-01", to: "2027-02-07" },
    found: "Ana: 7 dias seguidos (01/02 a 07/02)" },
  DAILY_HOURS: { facts: { workedMinutes: 1380, limitMinutes: 600, excessMinutes: 780 },
    found: "Ana: 23 h por dia, 13 h a mais (06/02, 07/02)" },
  WEEKLY_REST: { facts: { restDays: 1, requiredRestDays: 2, ...WEEK }, found: "Ana: 1 na semana de 01/02 a 07/02" },
  WEEKLY_HOURS: { facts: { ...HOURS, ...WEEK }, found: "Ana: 45 h, 3 h a mais (semana de 01/02 a 07/02)" },
  MONTHLY_AVERAGE: { facts: { ...HOURS, averageWeeklyMinutes: 2610, weeklyLimitMinutes: 2520 },
    found: "Ana: média de 43h30 por semana; 3 h a mais no mês" },
  INTRA_SHIFT_BREAK: { facts: { workedMinutes: 450, breakMinutes: 30, minBreakMinutes: 60, maxBreakMinutes: 120 },
    found: "Ana: intervalo de 30 min numa jornada de 7h30 (06/02, 07/02)" },
  SUNDAY_OFF: { facts: { sundaysWorked: 3, maxWeeks: 3 }, found: "Ana: 3 domingos seguidos (06/02, 07/02)" },
  HOLIDAY_COMPENSATION: { facts: { holiday: "2027-02-09", ...WEEK },
    found: "Ana: trabalha no feriado de 09/02 e não tem folga de feriado marcada" },
  SHIFT_OVERLAP: { facts: { firstEnd: "2027-02-07T07:00", secondStart: "2027-02-07T05:00" },
    found: "Ana: um turno vai até dom 07:00 e o outro começa dom 05:00" },
  OUTSIDE_EMPLOYMENT: { facts: {}, found: "Ana: 06/02, 07/02" },
  WORK_ON_ABSENCE: { facts: { absence: "VACATION" }, found: "Ana: Férias em 06/02, 07/02" },
  COVERAGE: { facts: { shiftId: "s-1", required: 2, scheduled: 1, missing: 1 },
    found: "Ana: Manhã, 06/02, 07/02: 1 de 2 pessoas" },
  BREAK_COVERAGE: { facts: { shiftId: "s-1", time: "2027-02-06T09:00", required: 2, working: 0 },
    found: "Ana: Manhã, 06/02, 07/02 às 09:00: 0 de 2 trabalhando" },
};

describe("groupViolations", () => {
  it.each(Object.entries(EXPECTED))("should tell what the schedule has for %s", (code, { facts, found }) => {
    const [group] = groupViolations([shortRest({ code: code as RuleCode, facts })], scheduleGrid());

    expect(group?.title).not.toBe("");
    expect(group?.findings).toMatchObject([{ key: "k-1", text: found }]);
  });

  it("should tell what the law asks, the source and the risk", () => {
    const [group] = groupViolations([shortRest()], scheduleGrid());

    expect(group?.rule).toBe("Lei: 11 h de descanso entre jornadas (CLT art. 66).");
    expect(group?.risk).toBe("o descanso que faltou pode ser cobrado como hora extra.");
  });

  it("should tell the law once for violations of the same rule and limit", () => {
    const violations = [shortRest(), shortRest({ key: "k-2" }),
      shortRest({ key: "k-3", facts: { ...shortRest().facts, requiredMinutes: 600 } })];

    const groups = groupViolations(violations, scheduleGrid());

    expect(groups.map(({ findings }) => findings.length)).toEqual([2, 1]);
  });
});
