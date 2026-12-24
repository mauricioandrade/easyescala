import { describe, expect, it } from "vitest";
import { PATTERN_TEMPLATES, schedulePattern, shift } from "@/test/fixtures/schedule";
import { dayOptions, describeCycle, fromTemplate } from "./patternRules";

const SHIFTS = [shift()];

describe("patternRules", () => {
  it("should offer an archived shift only when the pattern still uses it", () => {
    const labels = dayOptions(SHIFTS, ["s-1", "s-9", "s-9", null]).map((option) => option.label);

    expect(labels).toEqual(["Folga", "M · Manhã", "Turno arquivado"]);
  });

  it("should describe the cycle with shift codes, days off and unknown shifts", () => {
    const cycle = describeCycle(schedulePattern({ positions: ["s-1", null, "s-9"] }), SHIFTS);

    expect(cycle).toBe("M F ?");
  });

  it("should keep the typed name when applying a template", () => {
    const values = PATTERN_TEMPLATES.map((template) => fromTemplate(template, "s-1", "Frentistas"));

    expect(values.map((value) => value.name)).toEqual(["Frentistas", "Frentistas", "Frentistas"]);
  });
});
