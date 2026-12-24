import { useActiveEstablishments } from "@/hooks/useEstablishments";
import { QueryState } from "../QueryState";
import { EstablishmentHolidays } from "./EstablishmentHolidays";

export function HolidaysPanel() {
  const establishments = useActiveEstablishments();
  return (
    <QueryState isPending={establishments.isPending} error={establishments.error}
      isEmpty={establishments.data?.length === 0} emptyMessage="Cadastre uma unidade para ver os feriados dela."
      onRetry={() => void establishments.refetch()}>
      <EstablishmentHolidays establishments={establishments.data ?? []} />
    </QueryState>
  );
}
