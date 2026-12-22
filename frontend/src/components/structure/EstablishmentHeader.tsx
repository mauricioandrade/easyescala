import { CardAction, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import type { Establishment } from "@/types/structure";
import { ArchiveToggle, type ArchiveHandlers } from "./ArchiveToggle";
import { EstablishmentDialog } from "./EstablishmentDialog";

type EstablishmentHeaderProps = { establishment: Establishment; handlers: ArchiveHandlers };

export function EstablishmentHeader({ establishment, handlers }: EstablishmentHeaderProps) {
  const item = { kind: "establishment" as const, id: establishment.id, name: establishment.name };
  return (
    <CardHeader>
      <CardTitle><h2>{establishment.name}</h2></CardTitle>
      <CardDescription>{establishment.city} - {establishment.state}</CardDescription>
      <CardAction className="flex gap-2">
        {!establishment.archived && <EstablishmentDialog establishment={establishment} />}
        <ArchiveToggle item={item} archived={establishment.archived} handlers={handlers} />
      </CardAction>
    </CardHeader>
  );
}
