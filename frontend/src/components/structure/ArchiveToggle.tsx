import { Button } from "@/components/ui/button";
import type { StructureItem } from "@/types/structure";

export type ArchiveHandlers = {
  onArchive: (item: StructureItem) => void;
  onReactivate: (item: StructureItem) => void;
};

type ArchiveToggleProps = { item: StructureItem; archived: boolean; handlers: ArchiveHandlers };

export function ArchiveToggle({ item, archived, handlers }: ArchiveToggleProps) {
  const label = archived ? "Reativar" : "Arquivar";
  const onClick = archived ? handlers.onReactivate : handlers.onArchive;
  return (
    <Button variant="outline" size="sm" aria-label={`${label} ${item.name}`} onClick={() => onClick(item)}>
      {label}
    </Button>
  );
}
