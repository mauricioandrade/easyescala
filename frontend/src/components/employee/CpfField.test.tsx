import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { useForm } from "react-hook-form";
import { describe, expect, it } from "vitest";
import { formatCpf } from "@/utils/formatCpf";
import { CpfField } from "./CpfField";

function CpfHarness({ error }: { error?: string }) {
  const form = useForm({ defaultValues: { cpf: "" } });
  const registration = form.register("cpf", {
    onChange: (event: { target: { value: string } }) => form.setValue("cpf", formatCpf(event.target.value)),
  });
  return <CpfField id="cpf" registration={registration} error={error} />;
}

describe("CpfField", () => {
  it("should mask the digits while typing", async () => {
    render(<CpfHarness />);

    await userEvent.type(screen.getByLabelText("CPF"), "52998224725");

    expect(screen.getByLabelText("CPF")).toHaveValue("529.982.247-25");
  });

  it("should describe the field and its error to screen readers", () => {
    render(<CpfHarness error="Informe os 11 dígitos do CPF." />);

    const input = screen.getByRole("textbox", { name: "CPF" });
    expect(input).toHaveAccessibleDescription(/Digite só os números.*Informe os 11 dígitos do CPF\./);
    expect(input).toHaveAttribute("aria-invalid", "true");
    expect(input).toHaveAttribute("inputmode", "numeric");
  });
});
