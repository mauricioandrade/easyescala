import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { listDepartmentOptions } from "@/services/departmentService";
import type { DepartmentOption } from "@/types/structure";

export const DEPARTMENTS_KEY = ["departments"] as const;

export function useDepartmentOptions(): UseQueryResult<DepartmentOption[]> {
  return useQuery({ queryKey: DEPARTMENTS_KEY, queryFn: listDepartmentOptions });
}
