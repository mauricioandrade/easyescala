import { Button } from "@/components/ui/button";
import type { Shift } from "@/types/schedule";

type ShiftArchiveButtonProps = { shift: Shift; onToggleArchive: (shift: Shift) => void };

export function ShiftArchiveButton({ shift, onToggleArchive }: ShiftArchiveButtonProps) {
  const label = shift.archived ? "Reativar" : "Arquivar";
  return (
    <Button variant="outline" size="sm" aria-label={`${label} turno ${shift.code}`}
      onClick={() => onToggleArchive(shift)}>
      {label}
    </Button>
  );
}
