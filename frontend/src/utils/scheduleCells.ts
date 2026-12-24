import type { DayKind, GridCell, LockReason, Severity, ShiftRef, Violation } from "@/types/scheduleGrid";
import { longDate } from "./scheduleMonth";

export type CellMark = { severity: Severity; count: number };

export const DAY_KIND_LABELS: Record<Exclude<DayKind, "WORK">, { code: string; name: string }> = {
  UNSET: { code: "", name: "Sem escala" },
  REST: { code: "F", name: "Folga" },
  HOLIDAY_OFF: { code: "FF", name: "Folga de feriado" },
  VACATION: { code: "Fér", name: "Férias" },
  MEDICAL_LEAVE: { code: "At", name: "Atestado" },
  OTHER_LEAVE: { code: "Af", name: "Outro afastamento" },
};

export const LOCK_LABELS: Record<LockReason, string> = {
  BEFORE_ADMISSION: "Antes da admissão",
  DISMISSED: "Desligado",
  OTHER_DEPARTMENT: "Em outro setor",
};

export const SEVERITY_LABELS: Record<Severity, { one: string; many: string }> = {
  BLOCKING: { one: "problema impossível", many: "problemas impossíveis" },
  LEGAL_WARNING: { one: "aviso grave", many: "avisos graves" },
  ADVISORY: { one: "ponto de atenção", many: "pontos de atenção" },
};

const SEVERITY_ORDER: Severity[] = ["BLOCKING", "LEGAL_WARNING", "ADVISORY"];

export function countLabel(severity: Severity, count: number): string {
  return `${count} ${count === 1 ? SEVERITY_LABELS[severity].one : SEVERITY_LABELS[severity].many}`;
}

export function bySeverity(violations: Violation[]): { severity: Severity; violations: Violation[] }[] {
  return SEVERITY_ORDER
    .map((severity) => ({ severity, violations: violations.filter((violation) => violation.severity === severity) }))
    .filter((section) => section.violations.length > 0);
}

export function cellKey(employeeId: string, date: string): string {
  return `${employeeId}|${date}`;
}

export function marksByCell(violations: Violation[]): Map<string, CellMark> {
  const marks = new Map<string, CellMark>();
  for (const { employeeId, dates, severity, known } of violations) {
    if (known || !employeeId) continue;
    for (const date of dates) {
      const current = marks.get(cellKey(employeeId, date));
      marks.set(cellKey(employeeId, date), { severity: worst(severity, current?.severity),
        count: (current?.count ?? 0) + 1 });
    }
  }
  return marks;
}

export function cellCode(cell: GridCell, shift?: ShiftRef): string {
  if (cell.locked || !cell.kind) return "";
  return cell.kind === "WORK" ? (shift?.code ?? "?") : DAY_KIND_LABELS[cell.kind].code;
}

export function cellDescription(cell: GridCell, shift?: ShiftRef): string {
  if (cell.locked) return LOCK_LABELS[cell.locked];
  if (cell.kind !== "WORK") return DAY_KIND_LABELS[cell.kind ?? "UNSET"].name;
  const rest = cell.breakStart ? `, café ${cell.breakStart}` : "";
  return `${shift?.name ?? "Turno"}, ${cell.start}–${cell.end}${rest}`;
}

export function cellLabel(cell: GridCell, shift?: ShiftRef, mark?: CellMark): string {
  const problem = mark ? `. ${mark.count} ${mark.count === 1 ? "problema" : "problemas"}` : "";
  return `${longDate(cell.date)}: ${cellDescription(cell, shift)}${problem}`;
}

function worst(first: Severity, second: Severity = first): Severity {
  return SEVERITY_ORDER.indexOf(first) <= SEVERITY_ORDER.indexOf(second) ? first : second;
}
