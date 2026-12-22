import { Button } from "@/components/ui/button";
import type { Member } from "@/types/admin";
import type { Column } from "../DataTable";
import { StatusBadge } from "../StatusBadge";
import { ManagerDepartmentsDialog } from "./ManagerDepartmentsDialog";

function toggleLabel(manager: Member): string {
  return manager.status === "ACTIVE" ? "Desativar" : "Reativar";
}

function departmentNames(manager: Member): string {
  return (manager.departments ?? []).map((department) => department.name).join(", ") || "Nenhum setor";
}

export function managerColumns(onToggle: (manager: Member) => void): Column<Member>[] {
  return [
    { key: "name", header: "Nome", render: (manager) => manager.name },
    { key: "email", header: "E-mail", render: (manager) => manager.email },
    { key: "departments", header: "Setores", render: departmentNames },
    { key: "status", header: "Situação", render: (manager) => <StatusBadge status={manager.status} /> },
    {
      key: "actions",
      header: "Ações",
      render: (manager) => (
        <div className="flex gap-2">
          <ManagerDepartmentsDialog manager={manager} />
          <Button variant="outline" size="sm" aria-label={`${toggleLabel(manager)} ${manager.name}`}
            onClick={() => onToggle(manager)}>
            {toggleLabel(manager)}
          </Button>
        </div>
      ),
    },
  ];
}
