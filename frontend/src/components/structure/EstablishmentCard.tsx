import { Card, CardContent } from "@/components/ui/card";
import type { Establishment } from "@/types/structure";
import type { ArchiveHandlers } from "./ArchiveToggle";
import { DepartmentDialog } from "./DepartmentDialog";
import { DepartmentRow } from "./DepartmentRow";
import { EstablishmentHeader } from "./EstablishmentHeader";

type EstablishmentCardProps = { establishment: Establishment; handlers: ArchiveHandlers };

export function EstablishmentCard({ establishment, handlers }: EstablishmentCardProps) {
  return (
    <Card>
      <EstablishmentHeader establishment={establishment} handlers={handlers} />
      <CardContent className="grid gap-2">
        <ul aria-label={`Setores de ${establishment.name}`}>
          {establishment.departments.map((department) => (
            <DepartmentRow key={department.id} department={department} establishment={establishment}
              handlers={handlers} />
          ))}
        </ul>
        {!establishment.archived && (
          <div>
            <DepartmentDialog target={{ establishmentId: establishment.id }} establishmentName={establishment.name} />
          </div>
        )}
      </CardContent>
    </Card>
  );
}
