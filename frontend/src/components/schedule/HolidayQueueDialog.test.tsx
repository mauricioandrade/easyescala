import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { gridCell, gridRow, holidayQueue, scheduleGrid } from "@/test/fixtures/scheduleGrid";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { GridCell, HolidayQueue } from "@/types/scheduleGrid";
import { HolidayQueues } from "./HolidayQueues";

const DATE = "2027-02-09";
const REST: Partial<GridCell> = { kind: "REST", shiftId: null, start: null, end: null, breakStart: null };
const BRUNO_WORKS = { employeeId: "emp-2", date: DATE, kind: "WORK", shiftId: "s-1", breakStart: null };
const ANA_RESTS = { employeeId: "emp-1", date: DATE, kind: "REST", shiftId: null, breakStart: null };

async function openDialog(brunoCell: Partial<GridCell> = REST) {
  const rows = [gridRow({ cells: [gridCell({ date: DATE })] }),
    gridRow({ employeeId: "emp-2", name: "Bruno", cells: [gridCell({ date: DATE, ...brunoCell })] })];
  renderWithProviders(<HolidayQueues schedule={{ data: scheduleGrid({ rows }), etag: '"4"' }} />);
  await userEvent.click(screen.getByRole("button", { name: "Quem trabalha em 09/02" }));
  const dialog = within(screen.getByRole("dialog"));
  await dialog.findByRole("list", { name: "Ordem da fila" });
  return dialog;
}

function mockQueue(overrides: Partial<HolidayQueue>) {
  server.use(http.get("*/holiday-queue", () => HttpResponse.json(holidayQueue(overrides))));
}

describe("HolidayQueueDialog", () => {
  it("should apply the suggestion and give the day off to who leaves", async () => {
    const calls = captureRequests("patch", "*/api/v1/schedules/d-1/2027-02/days", scheduleGrid());
    const dialog = await openDialog();

    expect(dialog.getByText("(1 feriado no ano, trabalhou o último)")).toBeVisible();
    expect(dialog.getByText("Manhã:").closest("li")).toHaveTextContent("Manhã: Bruno");
    await userEvent.click(dialog.getByRole("button", { name: "Aplicar sugestão" }));

    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(calls[0]?.body).toEqual({ changes: [BRUNO_WORKS, ANA_RESTS] });
  });

  it("should keep the others working when asked", async () => {
    const calls = captureRequests("patch", "*/api/v1/schedules/d-1/2027-02/days", scheduleGrid());
    const dialog = await openDialog();

    await userEvent.click(dialog.getByRole("checkbox", { name: "Dar folga a quem sai do feriado: Ana" }));
    await userEvent.click(dialog.getByRole("button", { name: "Aplicar sugestão" }));

    await waitFor(() => expect(calls[0]?.body).toEqual({ changes: [BRUNO_WORKS] }));
  });

  it("should tell when the schedule already follows the suggestion", async () => {
    mockQueue({ byShift: [{ shiftId: "s-1", needed: 3, suggested: ["emp-1", "emp-2"] }] });

    const dialog = await openDialog({});

    expect(dialog.getByText("A escala já segue a sugestão.")).toBeVisible();
    expect(dialog.getByText("(falta 1)")).toBeVisible();
    expect(dialog.getByRole("button", { name: "Aplicar sugestão" })).toBeDisabled();
  });

  it("should explain when there is no holiday coverage", async () => {
    mockQueue({ byShift: [] });

    const dialog = await openDialog();

    expect(dialog.getByText(/cobertura mínima de feriado/)).toBeVisible();
  });
});
