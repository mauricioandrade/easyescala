import type { EmployeeDetail } from "@/types/employee";
import { APP_ACCESS_LABELS } from "@/utils/appAccessLabels";
import { APP_ACCESS_DESCRIPTIONS } from "@/utils/appAccessRules";
import { AppAccessActions } from "./AppAccessActions";

type AppAccessCardProps = { employee: EmployeeDetail };

export function AppAccessCard({ employee }: AppAccessCardProps) {
  return (
    <section aria-labelledby="app-access-title"
      className="grid content-start gap-3 rounded-lg border bg-background p-4">
      <h2 id="app-access-title" className="font-medium">Acesso ao app</h2>
      <p className="text-sm">
        <span className="font-medium">{APP_ACCESS_LABELS[employee.appAccess]}.</span>{" "}
        <span className="text-muted-foreground">{APP_ACCESS_DESCRIPTIONS[employee.appAccess]}</span>
      </p>
      {!employee.readOnly && <AppAccessActions employee={employee} />}
    </section>
  );
}
