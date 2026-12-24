import type { GridRow, RuleCode, ShiftRef, Violation } from "@/types/scheduleGrid";
import { problemPlace, type ProblemPlace } from "./problemCell";
import { DAY_KIND_LABELS } from "./scheduleCells";
import { momentFact, numberFact, textFact } from "./violationFacts";
import { daysLabel, LEGAL_TEXTS, type ViolationText } from "./violationTexts";

export const DISCLAIMER = "Estes avisos são uma orientação com base na lei. Não são um parecer jurídico.";

export type ViolationFinding = { key: string; text: string; place: ProblemPlace };

export type ViolationGroup = {
  id: string;
  code: RuleCode;
  employeeIds: string[];
  title: string;
  rule: string;
  risk?: string;
  findings: ViolationFinding[];
};

const TEXTS: Record<RuleCode, ViolationText> = {
  ...LEGAL_TEXTS,
  SHIFT_OVERLAP: {
    title: "Dois turnos ao mesmo tempo",
    rule: () => "uma pessoa não pode estar em dois turnos no mesmo horário",
    found: ({ facts }) => `um turno vai até ${momentFact(facts, "firstEnd")} e o outro começa `
      + momentFact(facts, "secondStart"),
  },
  OUTSIDE_EMPLOYMENT: {
    title: "Turno fora do período no setor",
    rule: () => "só dá para escalar quem está contratado e no setor no dia",
    found: ({ dates }) => daysLabel(dates),
  },
  WORK_ON_ABSENCE: {
    title: "Turno em dia de ausência",
    rule: () => "mude o dia para folga antes de colocar um turno",
    found: ({ facts, dates }) => `${absenceName(textFact(facts, "absence"))} em ${daysLabel(dates)}`,
  },
  COVERAGE: {
    title: "Menos gente que o mínimo",
    rule: () => "cobertura mínima definida pela empresa",
    found: ({ facts, dates }, shiftName) => `${shiftName}, ${daysLabel(dates)}: `
      + `${numberFact(facts, "scheduled")} de ${numberFact(facts, "required")} pessoas`,
  },
  BREAK_COVERAGE: {
    title: "Pouca gente durante o café",
    rule: () => "cobertura mínima definida pela empresa",
    found: ({ facts, dates }, shiftName) => `${shiftName}, ${daysLabel(dates)} às `
      + `${momentFact(facts, "time").split(" ").at(-1)}: ${numberFact(facts, "working")} de `
      + `${numberFact(facts, "required")} trabalhando`,
  },
};

export type ViolationNames = {
  shifts: Pick<ShiftRef, "id" | "name">[];
  rows: Pick<GridRow, "employeeId" | "name">[];
};

export function ruleTitle(code: RuleCode): string {
  return TEXTS[code].title;
}

/** One group for each rule and limit, so the law is told once for everyone it applies to. */
export function groupViolations(violations: Violation[], names: ViolationNames): ViolationGroup[] {
  const groups = new Map<string, ViolationGroup>();
  for (const violation of violations) {
    const text = TEXTS[violation.code];
    const rule = withSource(text.rule(violation.facts), violation.legalSource);
    const id = `${violation.code}|${rule}`;
    const group = groups.get(id)
      ?? { id, code: violation.code, employeeIds: [], title: text.title, rule, risk: text.risk, findings: [] };
    group.findings.push({ key: violation.key, text: findingText(violation, names), place: problemPlace(violation) });
    if (violation.employeeId && !group.employeeIds.includes(violation.employeeId)) {
      group.employeeIds.push(violation.employeeId);
    }
    groups.set(id, group);
  }
  return [...groups.values()];
}

function findingText(violation: Violation, names: ViolationNames): string {
  const shift = names.shifts.find(({ id }) => id === violation.facts.shiftId);
  const found = TEXTS[violation.code].found(violation, shift?.name ?? "Turno");
  const employee = names.rows.find(({ employeeId }) => employeeId === violation.employeeId);
  return employee ? `${employee.name}: ${found}` : found;
}

function withSource(rule: string, source: string | null): string {
  return source ? `Lei: ${rule} (${source}).` : `Regra: ${rule}.`;
}

function absenceName(kind: string): string {
  const names: Record<string, { name: string }> = DAY_KIND_LABELS;
  return names[kind]?.name ?? "Ausência";
}
