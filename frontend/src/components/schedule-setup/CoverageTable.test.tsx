import { screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { coverageRequirement, shift } from "@/test/fixtures/schedule";
import { departmentOption } from "@/test/fixtures/structure";
import { captureRequests } from "@/test/mocks/capture";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { STALE_DATA } from "@/utils/apiErrors";
import { CoveragePanel } from "./CoveragePanel";

async function typeSunday(value: string) {
  const sunday = await screen.findByLabelText("M, domingo");
  await userEvent.clear(sunday);
  await userEvent.type(sunday, value);
  await userEvent.click(screen.getByRole("button", { name: "Salvar" }));
}

describe("CoverageTable", () => {
  it("should save the edited coverage of every active shift with the current version", async () => {
    server.use(http.get("*/api/v1/shifts", () => HttpResponse.json([shift(), shift({ id: "s-2", code: "T" })])));
    const calls = captureRequests("put", "*/api/v1/coverage-requirements", [coverageRequirement({ sunday: 4 })]);
    renderWithProviders(<CoveragePanel />);

    await typeSunday("4");

    await waitFor(() => expect(calls).toHaveLength(1));
    expect(calls[0]?.ifMatch).toBe('"7"');
    expect(calls[0]?.url.searchParams.get("departmentId")).toBe("d-1");
    expect(calls[0]?.body).toEqual([
      coverageRequirement({ sunday: 4 }), { shiftId: "s-2", weekday: 0, saturday: 0, sunday: 0, holiday: 0 },
    ]);
  });

  it("should warn when someone changed the coverage first", async () => {
    server.use(http.put("*/api/v1/coverage-requirements", () => problem(412, "stale-version", "Dados alterados.")));
    renderWithProviders(<CoveragePanel />);

    await typeSunday("4");

    expect(await screen.findByRole("alert")).toHaveTextContent(STALE_DATA);
    expect(screen.getByLabelText("M, domingo")).toHaveValue("4");
  });

  it("should reject a value that is not a number of people", async () => {
    renderWithProviders(<CoveragePanel />);

    await typeSunday("dois");

    expect(await screen.findByText("Use um número de 0 a 999.")).toBeVisible();
    expect(screen.getByLabelText("M, domingo")).toHaveAttribute("aria-invalid", "true");
  });

  it("should ask for the department when there is more than one", async () => {
    server.use(http.get("*/api/v1/departments", () =>
      HttpResponse.json([departmentOption(), departmentOption({ id: "d-2", name: "Loja" })])));
    renderWithProviders(<CoveragePanel />);
    expect(await screen.findByLabelText("Setor")).toHaveValue("");
    expect(screen.queryByRole("table")).not.toBeInTheDocument();

    await userEvent.selectOptions(screen.getByLabelText("Setor"), "d-2");

    expect(await screen.findByLabelText("M, dia útil")).toHaveValue("3");
  });

  it("should ask for shifts before the coverage when there are none", async () => {
    server.use(http.get("*/api/v1/shifts", () => HttpResponse.json([])));

    renderWithProviders(<CoveragePanel />);

    expect(await screen.findByText(/Cadastre os turnos antes/)).toBeVisible();
  });
});
