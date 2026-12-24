import { Route, Routes } from "react-router";
import { AppShell } from "@/components/AppShell";
import { HomeRedirect } from "@/components/HomeRedirect";
import { RequireActiveCompany } from "@/components/RequireActiveCompany";
import { RequireAuth } from "@/components/RequireAuth";
import { RequirePlatformAdmin } from "@/components/RequirePlatformAdmin";
import { RequireRole } from "@/components/RequireRole";
import { ADMIN_ONLY, ALL_COMPANY_ROLES, MANAGEMENT_ROLES } from "@/utils/roles";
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
          {companyRoutes()}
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

function companyRoutes() {
  return (
    <Route element={<RequireActiveCompany />}>
      <Route path={ROUTES.home} element={<HomeRedirect />} />
      <Route element={<RequireRole roles={ADMIN_ONLY} />}>
        <Route path={ROUTES.adminMembers} element={<Views.AdminMembersView />} />
        <Route path={ROUTES.structure} element={<Views.StructureView />} />
        <Route path={ROUTES.managers} element={<Views.ManagersView />} />
        <Route path={ROUTES.scheduleSetup} element={<Views.ScheduleSetupView />} />
      </Route>
      <Route element={<RequireRole roles={MANAGEMENT_ROLES} />}>
        <Route path={ROUTES.schedule} element={<Views.ScheduleView />} />
        <Route path={ROUTES.employees} element={<Views.EmployeeListView />} />
        <Route path={ROUTES.employeeNew} element={<Views.EmployeeCreateView />} />
        <Route path={ROUTES.employee} element={<Views.EmployeeDetailView />} />
        <Route path={ROUTES.employeeEdit} element={<Views.EmployeeEditView />} />
      </Route>
      <Route element={<RequireRole roles={ALL_COMPANY_ROLES} />}>
        <Route path={ROUTES.myEmployee} element={<Views.MyEmployeeView />} />
      </Route>
    </Route>
  );
}
