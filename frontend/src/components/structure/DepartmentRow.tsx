import type { Department, Establishment } from "@/types/structure";
import { ArchiveToggle, type ArchiveHandlers } from "./ArchiveToggle";
import { DepartmentDialog } from "./DepartmentDialog";

type DepartmentRowProps = { department: Department; establishment: Establishment; handlers: ArchiveHandlers };

export function DepartmentRow({ department, establishment, handlers }: DepartmentRowProps) {
  const item = { kind: "department" as const, id: department.id, name: department.name };
  return (
    <li className="flex flex-wrap items-center justify-between gap-2 border-t py-2 first:border-t-0">
      <span className="flex items-center gap-2">
        {department.name}
        {department.archived && <span className="text-xs text-muted-foreground">(arquivado)</span>}
      </span>
      {!establishment.archived && (
        <span className="flex gap-2">
          {!department.archived && (
            <DepartmentDialog target={{ establishmentId: establishment.id, department }}
              establishmentName={establishment.name} />
          )}
          <ArchiveToggle item={item} archived={department.archived} handlers={handlers} />
        </span>
      )}
    </li>
  );
}
