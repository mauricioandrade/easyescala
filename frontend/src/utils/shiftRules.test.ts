import { describe, expect, it } from "vitest";
import { shiftHours } from "./shiftRules";

describe("shiftHours", () => {
  it.each([
    ["05:00", "13:00", "05:00–13:00"],
    ["22:00", "06:00", "22:00–06:00 (dia seguinte)"],
    ["07:00", "07:00", "07:00–07:00 (24 h)"],
  ])("should describe a shift from %s to %s", (start, end, expected) => {
    expect(shiftHours(start, end)).toBe(expected);
  });
});
