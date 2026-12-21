import { Route, Routes } from "react-router";
import { AppShell } from "@/components/AppShell";
import { RequireActiveCompany } from "@/components/RequireActiveCompany";
import { RequireAuth } from "@/components/RequireAuth";
import { RequirePlatformAdmin } from "@/components/RequirePlatformAdmin";
import { ROUTES } from "@/utils/sessionRoutes";
import * as Views from "@/views/lazyViews";

export function AppRoutes() {
  return (
    <Routes>
      <Route path={ROUTES.login} element={<Views.LoginView />} />
      <Route path={ROUTES.forgotPassword} element={<Views.ForgotPasswordView />} />
      <Route path={`${ROUTES.resetPassword}/:token`} element={<Views.ResetPasswordView />} />
      <Route element={<RequireAuth />}>
        <Route path={ROUTES.selectCompany} element={<Views.SelectCompanyView />} />
        <Route element={<AppShell />}>
          <Route path={ROUTES.changePassword} element={<Views.ChangePasswordView />} />
          <Route element={<RequireActiveCompany />}>
            <Route path={ROUTES.home} element={<Views.HomeView />} />
          </Route>
          <Route element={<RequirePlatformAdmin />}>
            <Route path={ROUTES.platform} element={<Views.HomeView />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Views.NotFoundView />} />
    </Routes>
  );
}
