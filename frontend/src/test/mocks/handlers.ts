import { http, HttpResponse, type HttpHandler } from "msw";
import { problem } from "./problem";
import { invitation, member, page, subscription } from "@/test/fixtures/admin";
import { invitationPreview } from "@/test/fixtures/invitation";
import { COMPANY_ETAG, companyDetail, companySummary, subscriptionChange } from "@/test/fixtures/platform";
import { EMPLOYEE_ETAG, employeeDetail, employeeSummary } from "@/test/fixtures/employee";
import {
  COVERAGE_ETAG, coverageRequirement, holiday, NATIONAL_HOLIDAY, PATTERN_TEMPLATES, schedulePattern, SETTINGS_ETAG,
  scheduleSettings, shift,
} from "@/test/fixtures/schedule";
import { companyAdminSession } from "@/test/fixtures/session";
import { department, departmentOption, establishment } from "@/test/fixtures/structure";
import { assignmentPreview, holidayBalance, patternAssignment } from "@/test/fixtures/employeeSchedule";
import { SCHEDULE_ETAG, scheduleGrid } from "@/test/fixtures/scheduleGrid";

export const handlers: HttpHandler[] = [
  http.get("*/api/v1/auth/session", () => HttpResponse.json(companyAdminSession())),
  http.post("*/api/v1/auth/login", () => HttpResponse.json(companyAdminSession())),
  http.post("*/api/v1/auth/logout", () => new HttpResponse(null, { status: 204 })),
  http.put("*/api/v1/auth/active-company", () => HttpResponse.json(companyAdminSession())),
  http.put("*/api/v1/auth/password", () => new HttpResponse(null, { status: 204 })),
  http.post("*/api/v1/public/password-resets", () => new HttpResponse(null, { status: 202 })),
  http.get("*/api/v1/public/password-resets/:token", () => new HttpResponse(null, { status: 204 })),
  http.post("*/api/v1/public/password-resets/:token", () => new HttpResponse(null, { status: 204 })),
  http.get("*/api/v1/public/invitations/:token", () => HttpResponse.json(invitationPreview())),
  http.post("*/api/v1/public/invitations/:token/accept", () => HttpResponse.json(companyAdminSession())),
  http.get("*/api/v1/me/employee", () => problem(404, "not-found", "Não encontrado.")),
  http.get("*/api/v1/subscription", () => HttpResponse.json(subscription())),
  http.get("*/api/v1/notifications", () => HttpResponse.json(page([]))),
  http.post("*/api/v1/notifications/:id/read", () => new HttpResponse(null, { status: 204 })),
  http.get("*/api/v1/members", () => HttpResponse.json(page([member()]))),
  http.patch("*/api/v1/members/:id", () => HttpResponse.json(member({ status: "INACTIVE" }))),
  http.get("*/api/v1/invitations", () => HttpResponse.json(page([invitation()]))),
  http.post("*/api/v1/invitations", () => HttpResponse.json(invitation(), { status: 201 })),
  http.post("*/api/v1/invitations/:id/resend", () => HttpResponse.json(invitation())),
  http.delete("*/api/v1/invitations/:id", () => new HttpResponse(null, { status: 204 })),
  http.get("*/api/v1/platform/companies", () => HttpResponse.json(page([companySummary()]))),
  http.post("*/api/v1/platform/companies", () => HttpResponse.json(companyDetail(), { status: 201 })),
  http.get("*/api/v1/platform/companies/:id", () =>
    HttpResponse.json(companyDetail(), { headers: { ETag: COMPANY_ETAG } })),
  http.patch("*/api/v1/platform/companies/:id/subscription", () =>
    HttpResponse.json(companyDetail({ status: "ACTIVE" }), { headers: { ETag: '"4"' } })),
  http.get("*/api/v1/platform/companies/:id/subscription-history", () =>
    HttpResponse.json(page([subscriptionChange()]))),
  http.post("*/api/v1/platform/companies/:id/admin-invitation/resend", () =>
    HttpResponse.json(companyDetail().firstAdminInvitation)),
  http.get("*/api/v1/establishments", () => HttpResponse.json(page([establishment()]))),
  http.post("*/api/v1/establishments", () => HttpResponse.json(establishment(), { status: 201 })),
  http.put("*/api/v1/establishments/:id", () => HttpResponse.json(establishment())),
  http.post("*/api/v1/establishments/:id/archive", () => HttpResponse.json(establishment({ archived: true }))),
  http.post("*/api/v1/establishments/:id/reactivate", () => HttpResponse.json(establishment())),
  http.get("*/api/v1/departments", () => HttpResponse.json([departmentOption()])),
  http.post("*/api/v1/departments", () => HttpResponse.json(department(), { status: 201 })),
  http.put("*/api/v1/departments/:id", () => HttpResponse.json(department())),
  http.post("*/api/v1/departments/:id/archive", () => HttpResponse.json(department({ archived: true }))),
  http.post("*/api/v1/departments/:id/reactivate", () => HttpResponse.json(department())),
  http.get("*/api/v1/employees", () => HttpResponse.json(page([employeeSummary()]))),
  http.get("*/api/v1/employees/job-titles", () => HttpResponse.json(["Frentista", "Caixa"])),
  http.post("*/api/v1/employees", () =>
    HttpResponse.json(employeeDetail(), { status: 201, headers: { ETag: EMPLOYEE_ETAG } })),
  http.get("*/api/v1/employees/:id", () => HttpResponse.json(employeeDetail(), { headers: { ETag: EMPLOYEE_ETAG } })),
  http.put("*/api/v1/employees/:id", () => HttpResponse.json(employeeDetail(), { headers: { ETag: '"4"' } })),
  http.get("*/api/v1/schedule-settings", () =>
    HttpResponse.json(scheduleSettings(), { headers: { ETag: SETTINGS_ETAG } })),
  http.put("*/api/v1/schedule-settings", () =>
    HttpResponse.json(scheduleSettings({ weekStart: "SATURDAY" }), { headers: { ETag: '"1"' } })),
  http.get("*/api/v1/shifts", () => HttpResponse.json([shift()])),
  http.post("*/api/v1/shifts", () => HttpResponse.json(shift(), { status: 201 })),
  http.put("*/api/v1/shifts/:id", () => HttpResponse.json(shift({ version: 1 }))),
  http.post("*/api/v1/shifts/:id/archive", () => HttpResponse.json(shift({ archived: true }))),
  http.post("*/api/v1/shifts/:id/reactivate", () => HttpResponse.json(shift())),
  http.get("*/api/v1/schedule-patterns", () => HttpResponse.json([schedulePattern()])),
  http.get("*/api/v1/schedule-patterns/templates", () => HttpResponse.json(PATTERN_TEMPLATES)),
  http.post("*/api/v1/schedule-patterns", () => HttpResponse.json(schedulePattern(), { status: 201 })),
  http.put("*/api/v1/schedule-patterns/:id", () => HttpResponse.json(schedulePattern({ version: 3 }))),
  http.post("*/api/v1/schedule-patterns/:id/archive", () => HttpResponse.json(schedulePattern({ archived: true }))),
  http.post("*/api/v1/schedule-patterns/:id/reactivate", () => HttpResponse.json(schedulePattern())),
  http.get("*/api/v1/holidays", () => HttpResponse.json([holiday(), NATIONAL_HOLIDAY])),
  http.post("*/api/v1/holidays", () => HttpResponse.json(holiday(), { status: 201 })),
  http.delete("*/api/v1/holidays/:id", () => new HttpResponse(null, { status: 204 })),
  http.get("*/api/v1/coverage-requirements", () =>
    HttpResponse.json([coverageRequirement()], { headers: { ETag: COVERAGE_ETAG } })),
  http.put("*/api/v1/coverage-requirements", () =>
    HttpResponse.json([coverageRequirement()], { headers: { ETag: '"8"' } })),
  http.get("*/api/v1/schedules/:departmentId/:month", () =>
    HttpResponse.json(scheduleGrid(), { headers: { ETag: SCHEDULE_ETAG } })),
  http.patch("*/api/v1/schedules/:departmentId/:month/days", () =>
    HttpResponse.json(scheduleGrid(), { headers: { ETag: '"1"' } })),
  http.post("*/api/v1/schedules/:departmentId/:month/regenerate", () =>
    HttpResponse.json(scheduleGrid(), { headers: { ETag: '"1"' } })),
  http.post("*/api/v1/schedules/:departmentId/:month/generate", () =>
    HttpResponse.json(scheduleGrid(), { status: 201, headers: { ETag: SCHEDULE_ETAG } })),
  http.get("*/api/v1/employees/:id/pattern-assignments", () => HttpResponse.json([patternAssignment()])),
  http.post("*/api/v1/employees/:id/pattern-assignments", () =>
    HttpResponse.json(patternAssignment(), { status: 201 })),
  http.post("*/api/v1/employees/:id/pattern-assignments/preview", () => HttpResponse.json(assignmentPreview())),
  http.get("*/api/v1/employees/:id/holiday-balance", () => HttpResponse.json(holidayBalance())),
  http.put("*/api/v1/employees/:id/holiday-balance/opening", () => HttpResponse.json(holidayBalance())),
];
