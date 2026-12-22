import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";

export async function fillEmployee(overrides: { cpf?: string; hours?: string } = {}) {
  await userEvent.type(await screen.findByLabelText("Nome"), "João Frentista");
  await userEvent.type(screen.getByLabelText("CPF"), overrides.cpf ?? "52998224725");
  await userEvent.type(screen.getByLabelText("Cargo"), "Frentista");
  await userEvent.type(screen.getByLabelText("Data de admissão"), "2026-12-22");
  await userEvent.type(screen.getByLabelText("Jornada contratual (horas por semana)"), overrides.hours ?? "42,5");
}
