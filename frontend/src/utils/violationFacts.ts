import type { ViolationFacts } from "@/types/scheduleGrid";
import { hoursLabel, shortDate, weekdayTime } from "./scheduleMonth";

export function numberFact(facts: ViolationFacts, name: string): number {
  const value = facts[name];
  return typeof value === "number" ? value : 0;
}

export function textFact(facts: ViolationFacts, name: string): string {
  const value = facts[name];
  return typeof value === "string" ? value : "";
}

export function hoursFact(facts: ViolationFacts, name: string): string {
  return hoursLabel(numberFact(facts, name));
}

export function dateFact(facts: ViolationFacts, name: string): string {
  const value = textFact(facts, name);
  return value ? shortDate(value) : "";
}

export function momentFact(facts: ViolationFacts, name: string): string {
  const value = textFact(facts, name);
  return value ? weekdayTime(value) : "";
}

export function periodFact(facts: ViolationFacts, from: string, to: string): string {
  return `${dateFact(facts, from)} a ${dateFact(facts, to)}`;
}
