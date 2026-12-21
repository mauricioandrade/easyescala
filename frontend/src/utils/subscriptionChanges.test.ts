import { describe, expect, it } from "vitest";
import { describeChanges } from "./subscriptionChanges";

describe("describeChanges", () => {
  it("should describe each change in plain Portuguese", () => {
    const lines = describeChanges({
      status: { from: "TRIAL", to: "ACTIVE" },
      trialEndsOn: { from: null, to: "2027-01-20" },
      plan: { from: "Básico", to: "Pro" },
    });

    expect(lines).toEqual(["Situação: Em teste → Ativo", "Fim do teste: — → 20/01/2027", "Plano: Básico → Pro"]);
  });

  it("should keep the raw name of an unknown field", () => {
    expect(describeChanges({ other: { from: 1, to: 2 } })).toEqual(["other: 1 → 2"]);
  });
});
