import { usePatternAssignments } from "@/hooks/usePatternAssignment";
import type { EmployeeDetail } from "@/types/employee";
import { describeAssignment, latestFirst } from "@/utils/assignmentRules";
import { QueryState } from "../QueryState";
import { PatternAssignmentDialog } from "./PatternAssignmentDialog";

export function PatternAssignmentCard({ employee }: { employee: EmployeeDetail }) {
  const assignments = usePatternAssignments(employee.id);
  const history = latestFirst(assignments.data ?? []);
  const canAssign = !employee.readOnly && employee.status !== "DISMISSED" && assignments.isSuccess;
  return (
    <section aria-labelledby="pattern-title" className="grid content-start gap-3 rounded-lg border bg-background p-4">
      <h2 id="pattern-title" className="font-medium">Padrão de escala</h2>
      <QueryState isPending={assignments.isPending} error={assignments.error} isEmpty={history.length === 0}
        emptyMessage="Sem padrão. Sem ele, os dias saem vazios no rascunho da escala."
        onRetry={() => void assignments.refetch()}>
        <ul aria-label="Padrões do funcionário" className="grid gap-1 text-sm">
          {history.map((assignment) => <li key={assignment.id}>{describeAssignment(assignment)}</li>)}
        </ul>
      </QueryState>
      {canAssign && <PatternAssignmentDialog employee={employee} current={history[0]} />}
    </section>
  );
}
