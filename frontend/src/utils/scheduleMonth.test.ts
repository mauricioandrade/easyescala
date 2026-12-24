import { describe, expect, it } from "vitest";
import { hoursLabel, isMonth, monthLabel, shiftMonth } from "./scheduleMonth";

describe("scheduleMonth", () => {
  it.each([[0, "0 h"], [2640, "44 h"], [2130, "35h30"], [30, "30 min"], [65, "1h05"]])(
    "should show %d minutes as %s", (minutes, expected) => {
      expect(hoursLabel(minutes)).toBe(expected);
    });

  it("should cross the year when moving between months", () => {
    expect([shiftMonth("2026-12", 1), shiftMonth("2027-01", -1)]).toEqual(["2027-01", "2026-12"]);
  });

  it("should name the month in Portuguese", () => {
    expect(monthLabel("2027-03")).toBe("março de 2027");
  });

  it("should accept only real months", () => {
    expect(["2027-02", "2027-13", "02/2027", ""].map(isMonth)).toEqual([true, false, false, false]);
  });
});
