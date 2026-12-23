import type { EmployeeHistory as History } from "@/types/employee";
import { formatDate } from "@/utils/formatDate";

export function EmployeeHistory({ history }: { history: History }) {
  return (
    <section aria-labelledby="history-title" className="grid gap-4 rounded-lg border bg-background p-4">
      <h2 id="history-title" className="font-medium">Histórico</h2>
      <div className="grid gap-4 md:grid-cols-2">
        <div className="grid content-start gap-2">
          <h3 className="text-sm text-muted-foreground">Setores</h3>
          <ul className="grid gap-1 text-sm">
            {history.assignments.map((assignment) => (
              <li key={assignment.id}>
                {assignment.department.establishmentName} · {assignment.department.name}, desde{" "}
                {formatDate(assignment.startDate)}
              </li>
            ))}
          </ul>
        </div>
        <EmploymentList employments={history.employments} />
      </div>
    </section>
  );
}

function EmploymentList({ employments }: { employments: History["employments"] }) {
  return (
    <div className="grid content-start gap-2">
      <h3 className="text-sm text-muted-foreground">Vínculos</h3>
      <ul className="grid gap-1 text-sm">
        {employments.map((employment) => (
          <li key={employment.admissionDate}>
            Admissão em {formatDate(employment.admissionDate)}
            {employment.dismissalDate ? `, desligamento em ${formatDate(employment.dismissalDate)}` : ", vínculo atual"}
          </li>
        ))}
      </ul>
    </div>
  );
}
