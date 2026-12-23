import { Button } from "@/components/ui/button";
import { useEmployeeInvitation } from "@/hooks/useEmployeeInvitation";
import type { EmployeeDetail } from "@/types/employee";
import { inviteBlocker } from "@/utils/appAccessRules";
import { InvitedActions } from "./InvitedActions";

export function AppAccessActions({ employee }: { employee: EmployeeDetail }) {
  const { invite } = useEmployeeInvitation(employee.id);
  const blocker = inviteBlocker(employee);
  if (employee.appAccess === "INVITED") return <InvitedActions employeeId={employee.id} />;
  if (employee.appAccess !== "NONE") return null;
  return (
    <div className="grid gap-1">
      <Button size="sm" className="justify-self-start" disabled={invite.isPending || Boolean(blocker)}
        aria-describedby={blocker ? `${employee.id}-invite-blocker` : undefined} onClick={() => invite.mutate()}>
        Convidar para o app
      </Button>
      {blocker && <p id={`${employee.id}-invite-blocker`} className="text-sm text-muted-foreground">{blocker}</p>}
    </div>
  );
}
