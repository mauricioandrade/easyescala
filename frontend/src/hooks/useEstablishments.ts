import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import {
  createDepartment, type NewDepartment, renameDepartment,
} from "@/services/departmentService";
import {
  createEstablishment, listEstablishments, updateEstablishment,
} from "@/services/establishmentService";
import type { Page } from "@/types/page";
import type { ArchiveStatus, Department, Establishment, EstablishmentInput } from "@/types/structure";
import { DEPARTMENTS_KEY } from "./useDepartmentOptions";

export const ESTABLISHMENTS_KEY = ["establishments"] as const;

const MAX_PAGE_SIZE = 100;

export type EstablishmentChange = { id?: string; input: EstablishmentInput };
export type DepartmentChange = { id?: string; department: NewDepartment };

export function useEstablishments(status: ArchiveStatus, page: number): UseQueryResult<Page<Establishment>> {
  return useQuery({
    queryKey: [...ESTABLISHMENTS_KEY, status, page],
    queryFn: () => listEstablishments(status, page),
    placeholderData: keepPreviousData,
  });
}

export function useActiveEstablishments(): UseQueryResult<Establishment[]> {
  return useQuery({
    queryKey: [...ESTABLISHMENTS_KEY, "ALL_ACTIVE"],
    queryFn: async () => (await listEstablishments("ACTIVE", 0, MAX_PAGE_SIZE)).content,
  });
}

export function useStructureMutation<TData, TVariables>(
  mutationFn: (variables: TVariables) => Promise<TData>,
): UseMutationResult<TData, Error, TVariables> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ESTABLISHMENTS_KEY });
      void queryClient.invalidateQueries({ queryKey: DEPARTMENTS_KEY });
    },
  });
}

export function useSaveEstablishment(): UseMutationResult<Establishment, Error, EstablishmentChange> {
  return useStructureMutation(({ id, input }: EstablishmentChange) =>
    id ? updateEstablishment(id, input) : createEstablishment(input));
}

export function useSaveDepartment(): UseMutationResult<Department, Error, DepartmentChange> {
  return useStructureMutation(({ id, department }: DepartmentChange) =>
    id ? renameDepartment(id, department.name) : createDepartment(department));
}
