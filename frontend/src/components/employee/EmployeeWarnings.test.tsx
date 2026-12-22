import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { EmployeeWarnings } from "./EmployeeWarnings";

const WARNING = {
  code: "contract-hours-above-weekly-limit",
  severity: "LEGAL_WARNING",
  message: "A jornada informada (43 h) passa do limite semanal de 42 h.",
  legalSource: "EC 141/2026",
};

describe("EmployeeWarnings", () => {
  it("should show the message and the legal source", () => {
    render(<EmployeeWarnings warnings={[WARNING]} />);

    expect(screen.getByRole("status")).toHaveTextContent(WARNING.message);
    expect(screen.getByText("Fonte: EC 141/2026")).toBeVisible();
  });

  it("should render nothing without warnings", () => {
    const { container } = render(<EmployeeWarnings warnings={[]} />);

    expect(container).toBeEmptyDOMElement();
  });
});
