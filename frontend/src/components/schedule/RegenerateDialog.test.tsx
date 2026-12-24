import { screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { gridRow, scheduleGrid } from "@/test/fixtures/scheduleGrid";
import { captureRequests } from "@/test/mocks/capture";
import { renderWithProviders } from "@/test/renderWithProviders";
import { RegenerateDialog } from "./RegenerateDialog";

describe("RegenerateDialog", () => {
  it("should regenerate only the chosen employee", async () => {
    const calls = captureRequests("post", "*/api/v1/schedules/d-1/2027-02/regenerate", scheduleGrid());
    const data = scheduleGrid({ rows: [gridRow(), gridRow({ employeeId: "emp-2", name: "Bruno" })] });
    renderWithProviders(<RegenerateDialog schedule={{ data, etag: '"4"' }} />);

    await userEvent.click(screen.getByRole("button", { name: "Regerar funcionários" }));
    const confirm = screen.getByRole("button", { name: "Regerar e perder as mudanças" });
    expect(confirm).toBeDisabled();
    await userEvent.click(screen.getByRole("checkbox", { name: "Ana" }));
    await userEvent.click(confirm);

    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(calls[0]).toMatchObject({ ifMatch: '"4"', body: { employeeIds: ["emp-1"] } });
  });
});
