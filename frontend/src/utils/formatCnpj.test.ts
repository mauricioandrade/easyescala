import { describe, expect, it } from "vitest";
import { CNPJ_FORMAT, formatCnpj, normalizeCnpj } from "./formatCnpj";

describe("formatCnpj", () => {
  it("should mask a numeric CNPJ", () => {
    expect(formatCnpj("12345678000195")).toBe("12.345.678/0001-95");
  });

  it("should mask an alphanumeric CNPJ in upper case", () => {
    expect(formatCnpj("12abc34501de35")).toBe("12.ABC.345/01DE-35");
  });

  it("should mask a partial value while typing", () => {
    expect(formatCnpj("123456")).toBe("12.345.6");
  });

  it("should drop punctuation and extra characters", () => {
    expect(normalizeCnpj("12.345.678/0001-95999")).toBe("12345678000195");
  });

  it("should accept letters only before the two check digits", () => {
    expect(CNPJ_FORMAT.test("12ABC34501DE35")).toBe(true);
    expect(CNPJ_FORMAT.test("12ABC34501DE3X")).toBe(false);
  });
});
