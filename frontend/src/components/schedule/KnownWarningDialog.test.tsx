import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { knownWarning, scheduleGrid, shortRest } from "@/test/fixtures/scheduleGrid";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { ViolationPanel } from "./ViolationPanel";

const URL = "*/api/v1/known-warnings";

async function openDialog() {
  renderWithProviders(<ViolationPanel grid={scheduleGrid()} />);
  await userEvent.click(screen.getByRole("button", { name: /^Marcar como conhecido/ }));
  return within(screen.getByRole("dialog"));
}

describe("known warnings", () => {
  it("should refuse a short reason", async () => {
    const calls = captureRequests("post", URL);
    const dialog = await openDialog();

    await userEvent.type(dialog.getByLabelText("Motivo"), "acordo");
    await userEvent.click(dialog.getByRole("button", { name: "Marcar" }));

    expect(await dialog.findByText("Escreva o motivo com pelo menos 10 letras.")).toBeVisible();
    expect(calls).toHaveLength(0);
  });

  it("should mark the warning for the chosen employees", async () => {
    const calls = captureRequests("post", URL, { id: "kw-1" });
    const dialog = await openDialog();

    expect(dialog.getByRole("checkbox", { name: "Ana" })).toBeChecked();
    await userEvent.type(dialog.getByLabelText("Motivo"), "acordo entre os frentistas");
    await userEvent.click(dialog.getByRole("button", { name: "Marcar" }));

    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(calls[0]?.body).toEqual(
      { ruleCode: "INTER_SHIFT_REST", employeeIds: ["emp-1"], reason: "acordo entre os frentistas" });
  });

  it("should not offer to mark warnings of a published schedule", () => {
    renderWithProviders(<ViolationPanel grid={scheduleGrid({ status: "PUBLISHED" })} />);

    expect(screen.queryByRole("button", { name: /^Marcar/ })).not.toBeInTheDocument();
  });

  it("should undo a known warning", async () => {
    server.use(http.get(URL, () => HttpResponse.json([knownWarning()])));
    const calls = captureRequests("delete", `${URL}/kw-1`);
    renderWithProviders(<ViolationPanel grid={scheduleGrid({ violations: [shortRest({ known: true })] })} />);

    await userEvent.click(await screen.findByText("Avisos conhecidos (1)"));
    expect(await screen.findByText(/acordo entre os frentistas/)).toBeVisible();
    await userEvent.click(screen.getByRole("button", { name: /^Desfazer/ }));

    await waitFor(() => expect(calls).toHaveLength(1));
  });
});
