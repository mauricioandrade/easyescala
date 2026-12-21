import { Route, Routes } from "react-router";
import { AppShell } from "@/components/AppShell";
import { RequireActiveCompany } from "@/components/RequireActiveCompany";
import { RequireAuth } from "@/components/RequireAuth";
import { RequireCompanyAdmin } from "@/components/RequireCompanyAdmin";
import { RequirePlatformAdmin } from "@/components/RequirePlatformAdmin";
import { ROUTES } from "@/utils/sessionRoutes";
import * as Views from "@/views/lazyViews";

export function AppRoutes() {
  return (
    <Routes>
      <Route path={ROUTES.login} element={<Views.LoginView />} />
      <Route path={ROUTES.forgotPassword} element={<Views.ForgotPasswordView />} />
      <Route path={`${ROUTES.resetPassword}/:token`} element={<Views.ResetPasswordView />} />
      <Route path={`${ROUTES.invitation}/:token`} element={<Views.AcceptInvitationView />} />
      <Route path={ROUTES.terms} element={<Views.TermsView />} />
      <Route path={ROUTES.privacy} element={<Views.PrivacyView />} />
      <Route element={<RequireAuth />}>
        <Route path={ROUTES.selectCompany} element={<Views.SelectCompanyView />} />
        <Route element={<AppShell />}>
          <Route path={ROUTES.changePassword} element={<Views.ChangePasswordView />} />
          <Route element={<RequireActiveCompany />}>
            <Route path={ROUTES.home} element={<Views.HomeView />} />
            <Route element={<RequireCompanyAdmin />}>
              <Route path={ROUTES.adminMembers} element={<Views.AdminMembersView />} />
            </Route>
          </Route>
          <Route element={<RequirePlatformAdmin />}>
            <Route path={ROUTES.platform} element={<Views.PlatformCompanyListView />} />
            <Route path={ROUTES.platformNewCompany} element={<Views.PlatformCompanyCreateView />} />
            <Route path={ROUTES.platformCompany} element={<Views.PlatformCompanyDetailView />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Views.NotFoundView />} />
    </Routes>
  );
}
