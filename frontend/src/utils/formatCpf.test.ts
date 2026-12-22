import { describe, expect, it } from "vitest";
import { formatCpf, normalizeCpf } from "./formatCpf";

describe("formatCpf", () => {
  it.each([
    ["529", "529"],
    ["5299", "529.9"],
    ["5299822", "529.982.2"],
    ["529982247", "529.982.247"],
    ["5299822472", "529.982.247-2"],
    ["52998224725", "529.982.247-25"],
    ["529.982.247-25999", "529.982.247-25"],
  ])("should mask %s as %s", (input, expected) => {
    expect(formatCpf(input)).toBe(expected);
  });

  it("should keep only the digits when normalizing", () => {
    expect(normalizeCpf("529.982.247-25")).toBe("52998224725");
  });
});
