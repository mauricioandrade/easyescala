import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { PageLoading } from "./PageLoading";

describe("PageLoading", () => {
  it("should announce the loading state", () => {
    render(<PageLoading />);

    expect(screen.getByRole("status")).toHaveTextContent("Carregando");
  });
});
