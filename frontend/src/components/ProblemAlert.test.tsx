import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { ApiError } from "@/types/apiError";
import { ProblemAlert } from "./ProblemAlert";

describe("ProblemAlert", () => {
  it("should show the server message of an api error", () => {
    render(<ProblemAlert error={new ApiError(422, { detail: "Assinatura suspensa." })} />);

    expect(screen.getByRole("alert")).toHaveTextContent("Assinatura suspensa.");
  });

  it("should call retry when the retry button is clicked", async () => {
    const onRetry = vi.fn();
    render(<ProblemAlert error={new Error("x")} onRetry={onRetry} />);

    await userEvent.click(screen.getByRole("button", { name: "Tentar de novo" }));

    expect(onRetry).toHaveBeenCalledOnce();
  });
});
