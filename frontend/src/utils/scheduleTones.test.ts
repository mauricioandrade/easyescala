import { describe, expect, it } from "vitest";
import { toneShifts } from "./scheduleTones";

describe("toneShifts", () => {
  it("should give each shift of the schedule its own color", () => {
    const shifts = ["M", "T", "N"].map((code) => ({ id: code, code, name: code, archived: false }));

    const tones = toneShifts(shifts).map(({ tone }) => tone);

    expect(new Set(tones).size).toBe(3);
  });
});
