import type { DismissalInput, EmployeeDetail, ReadmissionInput, TransferInput } from "@/types/employee";
import { apiDelete, apiPost, requestVersioned, type Versioned } from "./apiClient";

export type CommandTarget = { id: string; etag: string };

function employeeUrl(id: string, suffix: string): string {
  return `/api/v1/employees/${encodeURIComponent(id)}/${suffix}`;
}

function command(method: "POST" | "DELETE", url: string, options: { etag: string; body?: unknown }) {
  return requestVersioned<EmployeeDetail>(method, url, { body: options.body, ifMatch: options.etag });
}

export function transferEmployee(target: CommandTarget, input: TransferInput): Promise<Versioned<EmployeeDetail>> {
  return command("POST", employeeUrl(target.id, "transfers"), { etag: target.etag, body: input });
}

export function cancelTransfer(target: CommandTarget): Promise<Versioned<EmployeeDetail>> {
  return command("DELETE", employeeUrl(target.id, "transfers/pending"), { etag: target.etag });
}

export function dismissEmployee(target: CommandTarget, input: DismissalInput): Promise<Versioned<EmployeeDetail>> {
  return command("POST", employeeUrl(target.id, "dismissal"), { etag: target.etag, body: input });
}

export function cancelDismissal(target: CommandTarget): Promise<Versioned<EmployeeDetail>> {
  return command("DELETE", employeeUrl(target.id, "dismissal"), { etag: target.etag });
}

export function readmitEmployee(target: CommandTarget, input: ReadmissionInput): Promise<Versioned<EmployeeDetail>> {
  return command("POST", employeeUrl(target.id, "readmission"), { etag: target.etag, body: input });
}

export function inviteEmployee(id: string): Promise<EmployeeDetail> {
  return apiPost<EmployeeDetail>(employeeUrl(id, "invitation"));
}

export function revokeEmployeeInvitation(id: string): Promise<void> {
  return apiDelete(employeeUrl(id, "invitation"));
}
