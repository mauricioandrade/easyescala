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
export const HomeView = lazy(() => import("./HomeView").then((module) => ({ default: module.HomeView })));
export const NotFoundView = lazy(() => import("./NotFoundView").then((module) => ({ default: module.NotFoundView })));
