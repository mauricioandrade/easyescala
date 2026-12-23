import type { ReactElement } from "react";
import type { RenderResult } from "@testing-library/react";
import { Route, Routes } from "react-router";
import { RequireAuth } from "@/components/RequireAuth";
import { renderWithProviders } from "./renderWithProviders";

export function renderAuthenticated(ui: ReactElement): RenderResult {
  return renderWithProviders(
    <Routes>
      <Route element={<RequireAuth />}>
        <Route path="/" element={ui} />
      </Route>
    </Routes>,
  );
}
