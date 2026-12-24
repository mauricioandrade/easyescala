import { http, HttpResponse, type HttpHandler } from "msw";
import { assignmentPreview, holidayBalance, patternAssignment } from "@/test/fixtures/employeeSchedule";
import { holidayQueue, SCHEDULE_ETAG, scheduleGrid } from "@/test/fixtures/scheduleGrid";

export const scheduleHandlers: HttpHandler[] = [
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
  http.post("*/api/v1/schedules/:departmentId/:month/publish", () =>
    HttpResponse.json(scheduleGrid({ status: "PUBLISHED" }), { headers: { ETag: '"1"' } })),
  http.get("*/api/v1/schedules/:departmentId/:month/holiday-queue", () => HttpResponse.json(holidayQueue())),
  http.get("*/api/v1/known-warnings", () => HttpResponse.json([])),
  http.post("*/api/v1/known-warnings", () => HttpResponse.json({ id: "kw-1" }, { status: 201 })),
  http.delete("*/api/v1/known-warnings/:id", () => new HttpResponse(null, { status: 204 })),
];
