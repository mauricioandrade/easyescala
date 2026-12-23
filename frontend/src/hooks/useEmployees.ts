import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import type { Versioned } from "@/services/apiClient";
import {
  createEmployee, getEmployee, listEmployees, listJobTitles, updateEmployee,
} from "@/services/employeeService";
import type { EmployeeDetail, EmployeeFilter, EmployeeInput, EmployeeSummary, NewEmployee } from "@/types/employee";
import type { Page } from "@/types/page";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";
import { SUBSCRIPTION_KEY } from "./useSubscription";

export const EMPLOYEES_KEY = ["employees"] as const;

export type EmployeeUpdate = { id: string; input: EmployeeInput; etag: string };

export function useEmployees(filter: EmployeeFilter): UseQueryResult<Page<EmployeeSummary>> {
  return useQuery({
    queryKey: [...EMPLOYEES_KEY, "list", filter],
    queryFn: () => listEmployees(filter),
    staleTime: SHARED_DATA_STALE_TIME_MS,
    placeholderData: keepPreviousData,
  });
}

export function useEmployee(id: string): UseQueryResult<Versioned<EmployeeDetail>> {
  return useQuery({
    queryKey: [...EMPLOYEES_KEY, "detail", id],
    queryFn: () => getEmployee(id),
    staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

export function useJobTitles(): UseQueryResult<string[]> {
  return useQuery({ queryKey: [...EMPLOYEES_KEY, "job-titles"], queryFn: listJobTitles });
}

export function useEmployeeMutation<TVariables>(
  mutationFn: (variables: TVariables) => Promise<Versioned<EmployeeDetail>>,
): UseMutationResult<Versioned<EmployeeDetail>, Error, TVariables> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: EMPLOYEES_KEY });
      void queryClient.invalidateQueries({ queryKey: SUBSCRIPTION_KEY });
    },
  });
}

export function useCreateEmployee(): UseMutationResult<Versioned<EmployeeDetail>, Error, NewEmployee> {
  return useEmployeeMutation(createEmployee);
}

export function useUpdateEmployee(): UseMutationResult<Versioned<EmployeeDetail>, Error, EmployeeUpdate> {
  return useEmployeeMutation(({ id, input, etag }: EmployeeUpdate) => updateEmployee(id, { input, etag }));
}
