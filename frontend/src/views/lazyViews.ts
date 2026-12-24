import { lazy } from "react";

export const LoginView = lazy(() => import("./LoginView").then((module) => ({ default: module.LoginView })));
export const ForgotPasswordView = lazy(() =>
  import("./ForgotPasswordView").then((module) => ({ default: module.ForgotPasswordView })),
);
export const ResetPasswordView = lazy(() =>
  import("./ResetPasswordView").then((module) => ({ default: module.ResetPasswordView })),
);
export const SelectCompanyView = lazy(() =>
  import("./SelectCompanyView").then((module) => ({ default: module.SelectCompanyView })),
);
export const ChangePasswordView = lazy(() =>
  import("./ChangePasswordView").then((module) => ({ default: module.ChangePasswordView })),
);
export const AdminMembersView = lazy(() =>
  import("./AdminMembersView").then((module) => ({ default: module.AdminMembersView })),
);
export const PlatformCompanyListView = lazy(() =>
  import("./PlatformCompanyListView").then((module) => ({ default: module.PlatformCompanyListView })),
);
export const PlatformCompanyCreateView = lazy(() =>
  import("./PlatformCompanyCreateView").then((module) => ({ default: module.PlatformCompanyCreateView })),
);
export const PlatformCompanyDetailView = lazy(() =>
  import("./PlatformCompanyDetailView").then((module) => ({ default: module.PlatformCompanyDetailView })),
);
export const NotFoundView = lazy(() => import("./NotFoundView").then((module) => ({ default: module.NotFoundView })));
export const AcceptInvitationView = lazy(() =>
  import("./AcceptInvitationView").then((module) => ({ default: module.AcceptInvitationView })),
);
export const TermsView = lazy(() => import("./TermsView").then((module) => ({ default: module.TermsView })));
export const PrivacyView = lazy(() => import("./PrivacyView").then((module) => ({ default: module.PrivacyView })));
export const StructureView = lazy(() =>
  import("./StructureView").then((module) => ({ default: module.StructureView })),
);
export const ManagersView = lazy(() =>
  import("./ManagersView").then((module) => ({ default: module.ManagersView })),
);
export const EmployeeListView = lazy(() =>
  import("./EmployeeListView").then((module) => ({ default: module.EmployeeListView })),
);
export const EmployeeCreateView = lazy(() =>
  import("./EmployeeCreateView").then((module) => ({ default: module.EmployeeCreateView })),
);
export const EmployeeEditView = lazy(() =>
  import("./EmployeeEditView").then((module) => ({ default: module.EmployeeEditView })),
);
export const MyEmployeeView = lazy(() =>
  import("./MyEmployeeView").then((module) => ({ default: module.MyEmployeeView })),
);
export const EmployeeDetailView = lazy(() =>
  import("./EmployeeDetailView").then((module) => ({ default: module.EmployeeDetailView })),
);
export const ScheduleSetupView = lazy(() =>
  import("./ScheduleSetupView").then((module) => ({ default: module.ScheduleSetupView })),
);
export const ScheduleView = lazy(() => import("./ScheduleView").then((module) => ({ default: module.ScheduleView })));
