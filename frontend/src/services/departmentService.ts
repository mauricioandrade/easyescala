import type { Department, DepartmentOption } from "@/types/structure";
import { apiGet, apiPost, apiPut } from "./apiClient";

const DEPARTMENTS_URL = "/api/v1/departments";

export type NewDepartment = { establishmentId: string; name: string };

function departmentUrl(id: string): string {
  return `${DEPARTMENTS_URL}/${encodeURIComponent(id)}`;
}

export function listDepartmentOptions(): Promise<DepartmentOption[]> {
  return apiGet<DepartmentOption[]>(DEPARTMENTS_URL);
}

export function createDepartment(department: NewDepartment): Promise<Department> {
  return apiPost<Department>(DEPARTMENTS_URL, department);
}

export function renameDepartment(id: string, name: string): Promise<Department> {
  return apiPut<Department>(departmentUrl(id), { name });
}

export function archiveDepartment(id: string): Promise<Department> {
  return apiPost<Department>(`${departmentUrl(id)}/archive`);
}

export function reactivateDepartment(id: string): Promise<Department> {
  return apiPost<Department>(`${departmentUrl(id)}/reactivate`);
}
