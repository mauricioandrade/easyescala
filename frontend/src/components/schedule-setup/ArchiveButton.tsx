import { Button } from "@/components/ui/button";

type ArchiveButtonProps = { itemName: string; archived: boolean; onClick: () => void };

export function ArchiveButton({ itemName, archived, onClick }: ArchiveButtonProps) {
  const label = archived ? "Reativar" : "Arquivar";
  return (
    <Button variant="outline" size="sm" aria-label={`${label} ${itemName}`} onClick={onClick}>
      {label}
    </Button>
  );
}
