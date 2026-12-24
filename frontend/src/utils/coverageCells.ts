import type { GridCoverage } from "@/types/scheduleGrid";
import { longDate } from "./scheduleMonth";

export function isBelowMinimum({ scheduled, required }: GridCoverage): boolean {
  return scheduled < required;
}

export function coverageLabel(date: string, coverage?: GridCoverage): string {
  if (!coverage) return `${longDate(date)}: ninguém`;
  const minimum = coverage.required > 0 ? `, mínimo ${coverage.required}` : "";
  const missing = isBelowMinimum(coverage) ? ", abaixo do mínimo" : "";
  const breaks = coverage.breakGaps.map(({ time, working }) => `, só ${working} trabalhando no café das ${time}`);
  return `${longDate(date)}: ${coverage.scheduled}${minimum}${missing}${breaks.join("")}`;
}
