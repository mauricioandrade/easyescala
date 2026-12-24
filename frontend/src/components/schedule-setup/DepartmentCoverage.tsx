import { useCoverage } from "@/hooks/useCoverage";
import { useShifts } from "@/hooks/useShifts";
import { QueryState } from "../QueryState";
import { CoverageTable } from "./CoverageTable";

export function DepartmentCoverage({ departmentId }: { departmentId: string }) {
  const coverage = useCoverage(departmentId);
  const shifts = useShifts("ACTIVE");
  const formKey = [coverage.data?.etag, ...(shifts.data ?? []).map((shift) => shift.id)].join();
  return (
    <QueryState isPending={coverage.isPending || shifts.isPending} error={coverage.error ?? shifts.error}
      isEmpty={shifts.data?.length === 0} emptyMessage="Cadastre os turnos antes de definir a cobertura."
      onRetry={() => void Promise.all([coverage.refetch(), shifts.refetch()])}>
      {coverage.data && shifts.data && (
        <CoverageTable key={formKey} departmentId={departmentId} shifts={shifts.data} coverage={coverage.data} />
      )}
    </QueryState>
  );
}
