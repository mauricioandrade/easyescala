import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { DataTable } from "./DataTable";
import { Pagination } from "./Pagination";
import { StatusBadge } from "./StatusBadge";

type Row = { id: string; name: string };

describe("DataTable", () => {
  it("should render one row per item with the column headers", () => {
    render(<DataTable<Row> caption="Pessoas" rows={[{ id: "1", name: "Ana" }, { id: "2", name: "Bia" }]}
      columns={[{ key: "name", header: "Nome", render: (row) => row.name }]} getRowId={(row) => row.id} />);

    expect(screen.getByRole("columnheader", { name: "Nome" })).toBeVisible();
    expect(screen.getAllByRole("row")).toHaveLength(3);
  });
});

describe("Pagination", () => {
  it("should go to the next page", async () => {
    const onPageChange = vi.fn();
    render(<Pagination page={0} totalPages={3} onPageChange={onPageChange} />);

    await userEvent.click(screen.getByRole("button", { name: "Próxima" }));

    expect(onPageChange).toHaveBeenCalledWith(1);
    expect(screen.getByRole("button", { name: "Anterior" })).toBeDisabled();
  });

  it("should hide itself when there is only one page", () => {
    render(<Pagination page={0} totalPages={1} onPageChange={vi.fn()} />);

    expect(screen.queryByRole("navigation")).not.toBeInTheDocument();
  });
});

describe("StatusBadge", () => {
  it("should show the Portuguese label of the status", () => {
    render(<StatusBadge status="PENDING" />);

    expect(screen.getByText("Pendente")).toBeVisible();
  });
});
