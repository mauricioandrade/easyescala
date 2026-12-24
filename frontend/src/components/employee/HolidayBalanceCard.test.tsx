import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { employeeDetail } from "@/test/fixtures/employee";
import { holidayBalance } from "@/test/fixtures/employeeSchedule";
import { sessionWithRole } from "@/test/fixtures/session";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { renderAuthenticated } from "@/test/renderAuthenticated";
import { HolidayBalanceCard } from "./HolidayBalanceCard";

const OPENING_BUTTON = { name: "Informar saldo inicial" };

function renderCard() {
  renderAuthenticated(<HolidayBalanceCard employee={employeeDetail()} />);
  return screen.findByRole("list", { name: "Histórico de feriados" });
}

describe("HolidayBalanceCard", () => {
  it("should show the balance and the latest entries first", async () => {
    const history = within(await renderCard());

    expect(screen.getByText("2 folgas devidas")).toBeVisible();
    expect(history.getAllByRole("listitem").map((item) => item.textContent)).toEqual([
      "12/02/2027: folga de feriado (−1)", "09/02/2027: trabalhou no feriado (+1)",
      "Saldo inicial em 01/01/2027: 2 folgas devidas (Planilha)"]);
  });

  it("should not offer the opening to a manager", async () => {
    server.use(http.get("*/api/v1/auth/session", () => HttpResponse.json(sessionWithRole("MANAGER"))));

    await renderCard();

    expect(screen.queryByRole("button", OPENING_BUTTON)).not.toBeInTheDocument();
  });

  it("should let the admin save the opening", async () => {
    const calls = captureRequests("put", "*/api/v1/employees/emp-1/holiday-balance/opening",
      holidayBalance({ balance: 5 }));
    await renderCard();
    await userEvent.click(screen.getByRole("button", OPENING_BUTTON));
    const owed = screen.getByLabelText("Folgas devidas");

    await userEvent.clear(owed);
    await userEvent.type(owed, "999");
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));
    expect(await screen.findByText("Use um número de 0 a 365.")).toBeVisible();
    await userEvent.clear(owed);
    await userEvent.type(owed, "5");
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(calls[0]?.body).toEqual({ asOf: "2027-01-01", owedDays: 5, holidaysWorkedInYear: 1, note: "Planilha" });
    expect(screen.getByText("5 folgas devidas")).toBeVisible();
  });
});
