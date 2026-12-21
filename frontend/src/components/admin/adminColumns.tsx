import { Button } from "@/components/ui/button";
import type { Member } from "@/types/admin";
import type { Column } from "../DataTable";
import { StatusBadge } from "../StatusBadge";

function toggleLabel(member: Member): string {
  return member.status === "ACTIVE" ? "Desativar" : "Reativar";
}

export function adminColumns(onToggle: (member: Member) => void): Column<Member>[] {
  return [
    { key: "name", header: "Nome", render: (member) => member.name },
    { key: "email", header: "E-mail", render: (member) => member.email },
    { key: "status", header: "Situação", render: (member) => <StatusBadge status={member.status} /> },
    {
      key: "actions",
      header: "Ações",
      render: (member) => (
        <Button variant="outline" size="sm" aria-label={`${toggleLabel(member)} ${member.name}`}
          onClick={() => onToggle(member)}>
          {toggleLabel(member)}
        </Button>
      ),
    },
  ];
}
