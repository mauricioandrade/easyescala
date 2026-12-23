import { useSearchParams } from "react-router";
import type { EmployeeFilter } from "@/types/employee";

export type EmployeeFilterChanges = { q?: string; establishmentId?: string; departmentId?: string; status?: string };

type EmployeeFilters = {
  filter: EmployeeFilter;
  hasFilter: boolean;
  apply: (changes: EmployeeFilterChanges) => void;
  goToPage: (page: number) => void;
};

function optional(value: string | null | undefined): string | undefined {
  return value?.trim() || undefined;
}

export function useEmployeeFilters(): EmployeeFilters {
  const [params, setParams] = useSearchParams();
  const filter: EmployeeFilter = {
    q: optional(params.get("q")),
    establishmentId: optional(params.get("unidade")),
    departmentId: optional(params.get("setor")),
    status: params.get("situacao") === "DISMISSED" ? "DISMISSED" : "CURRENT",
    page: Number(params.get("pagina") ?? 0),
  };
  const apply = (changes: EmployeeFilterChanges) => {
    const entries = { q: changes.q, unidade: changes.establishmentId, setor: changes.departmentId,
      situacao: changes.status === "DISMISSED" ? "DISMISSED" : undefined };
    const next = new URLSearchParams();
    Object.entries(entries).forEach(([key, value]) => optional(value) && next.set(key, optional(value) ?? ""));
    setParams(next);
  };
  const goToPage = (page: number) => {
    const next = new URLSearchParams(params);
    next.set("pagina", String(page));
    setParams(next);
  };
  const hasFilter = Boolean(filter.q || filter.establishmentId || filter.departmentId || filter.status === "DISMISSED");
  return { filter, hasFilter, apply, goToPage };
}
