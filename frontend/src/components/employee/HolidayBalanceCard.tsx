import { useHolidayBalance } from "@/hooks/useHolidayBalance";
import { useIsCompanyAdmin } from "@/hooks/useIsCompanyAdmin";
import type { EmployeeDetail } from "@/types/employee";
import { QueryState } from "../QueryState";
import { HolidayBalanceSummary } from "./HolidayBalanceSummary";
import { HolidayOpeningDialog } from "./HolidayOpeningDialog";

export function HolidayBalanceCard({ employee }: { employee: EmployeeDetail }) {
  const balance = useHolidayBalance(employee.id);
  const isAdmin = useIsCompanyAdmin();
  const canSetOpening = isAdmin && employee.status !== "DISMISSED" && balance.data;
  return (
    <section aria-labelledby="holiday-title" className="grid content-start gap-3 rounded-lg border bg-background p-4">
      <h2 id="holiday-title" className="font-medium">Folgas de feriado</h2>
      <QueryState isPending={balance.isPending} error={balance.error} isEmpty={false} emptyMessage=""
        onRetry={() => void balance.refetch()}>
        {balance.data && <HolidayBalanceSummary balance={balance.data} />}
      </QueryState>
      {canSetOpening && <HolidayOpeningDialog employeeId={employee.id} opening={balance.data.opening} />}
    </section>
  );
}
