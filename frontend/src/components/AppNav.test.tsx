import { screen, within } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { myEmployee } from "@/test/fixtures/me";
import { sessionWithRole } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { renderAuthenticated } from "@/test/renderAuthenticated";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { AppNav } from "./AppNav";

function SessionNav() {
  return <AppNav session={useAuthenticatedSession()} />;
}

describe("AppNav", () => {
  it("should show my data to a manager linked to an employee record", async () => {
    server.use(
      http.get("*/api/v1/auth/session", () => HttpResponse.json(sessionWithRole("MANAGER"))),
      http.get("*/api/v1/me/employee", () => HttpResponse.json(myEmployee())),
    );

    renderAuthenticated(<SessionNav />);

    const nav = await screen.findByRole("navigation", { name: "Principal" });
    expect(await within(nav).findByRole("link", { name: "Meus dados" })).toBeVisible();
  });

  it("should hide my data from a manager without employee record", async () => {
    server.use(http.get("*/api/v1/auth/session", () => HttpResponse.json(sessionWithRole("MANAGER"))));

    renderAuthenticated(<SessionNav />);

    const nav = await screen.findByRole("navigation", { name: "Principal" });
    expect(within(nav).getByRole("link", { name: "Funcionários" })).toBeVisible();
    expect(within(nav).queryByRole("link", { name: "Meus dados" })).not.toBeInTheDocument();
  });
});
