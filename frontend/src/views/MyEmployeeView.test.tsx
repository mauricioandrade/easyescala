import { screen } from "@testing-library/react";
import { delay, http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { myEmployee } from "@/test/fixtures/me";
import { sessionWithRole } from "@/test/fixtures/session";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderAuthenticated } from "@/test/renderAuthenticated";
import { MyEmployeeView } from "./MyEmployeeView";

function mockMyEmployee(response: () => Response | Promise<Response>) {
  server.use(
    http.get("*/api/v1/auth/session", () => HttpResponse.json(sessionWithRole("EMPLOYEE"))),
    http.get("*/api/v1/me/employee", response),
  );
}

describe("MyEmployeeView", () => {
  it("should show the loading state", async () => {
    mockMyEmployee(async () => {
      await delay("infinite");
      return HttpResponse.json(myEmployee());
    });

    renderAuthenticated(<MyEmployeeView />);

    expect(await screen.findByRole("status")).toHaveTextContent("Carregando");
  });

  it("should show own data and the unpublished schedule notice", async () => {
    mockMyEmployee(() => HttpResponse.json(myEmployee()));

    renderAuthenticated(<MyEmployeeView />);

    expect(await screen.findByText("João Frentista")).toBeVisible();
    expect(screen.getByText("Pista")).toBeVisible();
    expect(screen.getByText("Posto Centro")).toBeVisible();
    expect(screen.getByText("Ativo")).toBeVisible();
    expect(screen.getByText(/Sua escala ainda não foi publicada/)).toBeVisible();
  });

  it("should explain when the user has no employee record", async () => {
    mockMyEmployee(() => problem(404, "not-found", "Não encontrado."));

    renderAuthenticated(<MyEmployeeView />);

    expect(await screen.findByText(/ainda não está ligado a um cadastro de funcionário/)).toBeVisible();
    expect(screen.queryByText(/Sua escala ainda não foi publicada/)).not.toBeInTheDocument();
  });

  it("should show the error with a retry option", async () => {
    mockMyEmployee(() => problem(500, "internal", "Falhou."));

    renderAuthenticated(<MyEmployeeView />);

    expect(await screen.findByText("Não foi possível carregar")).toBeVisible();
    expect(screen.getByRole("button", { name: /tentar/i })).toBeVisible();
  });
});
