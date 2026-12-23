import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http } from "msw";
import { describe, expect, it } from "vitest";
import { captureRequests } from "@/test/mocks/capture";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { StructureView } from "./StructureView";

async function fillEstablishment() {
  await userEvent.type(screen.getByLabelText("Nome"), "Posto Norte");
  await userEvent.type(screen.getByLabelText("UF"), "pe");
  await userEvent.type(screen.getByLabelText("Município"), "Olinda");
}

describe("StructureView actions", () => {
  it("should create an establishment with the state in upper case", async () => {
    const calls = captureRequests("post", "*/api/v1/establishments", { name: "Posto Norte" });
    renderWithProviders(<StructureView />);

    await userEvent.click(screen.getByRole("button", { name: "Nova unidade" }));
    await fillEstablishment();
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    expect(calls[0]?.body).toEqual({ name: "Posto Norte", state: "PE", city: "Olinda" });
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("should show a repeated establishment name on the name field", async () => {
    server.use(http.post("*/api/v1/establishments", () =>
      problem(409, "establishment-name-taken", "Já existe uma unidade com esse nome.")));
    renderWithProviders(<StructureView />);

    await userEvent.click(screen.getByRole("button", { name: "Nova unidade" }));
    await fillEstablishment();
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    expect(await screen.findByText("Já existe uma unidade com esse nome.")).toBeVisible();
    expect(screen.getByLabelText("Nome")).toHaveAttribute("aria-invalid", "true");
  });

  it("should create a department in the establishment", async () => {
    const calls = captureRequests("post", "*/api/v1/departments", { name: "Caixa" });
    renderWithProviders(<StructureView />);

    await userEvent.click(await screen.findByRole("button", { name: "Novo setor em Posto Centro" }));
    await userEvent.type(screen.getByLabelText("Nome do setor"), "Caixa");
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    expect(calls[0]?.body).toEqual({ establishmentId: "e-1", name: "Caixa" });
  });

  it("should validate the form before sending", async () => {
    renderWithProviders(<StructureView />);

    await userEvent.click(screen.getByRole("button", { name: "Nova unidade" }));
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    expect(await screen.findByText("Informe o nome.")).toBeVisible();
    expect(screen.getByText("Use a sigla do estado, como PE.")).toBeVisible();
  });

  it("should show why archiving a department was refused", async () => {
    server.use(http.post("*/api/v1/departments/:id/archive", () =>
      problem(422, "department-has-active-employees", "Há 2 funcionários ativos neste setor.")));
    renderWithProviders(<StructureView />);

    await userEvent.click(await screen.findByRole("button", { name: "Arquivar Pista" }));
    await userEvent.click(screen.getByRole("button", { name: "Arquivar" }));

    expect(await screen.findByText("Há 2 funcionários ativos neste setor.")).toBeVisible();
  });
});
