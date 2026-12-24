import type { ReactNode } from "react";
import { Dialog, DialogContent, DialogDescription, DialogTitle } from "@/components/ui/dialog";
import { daysCount } from "@/utils/gridSelection";

type PickerDialogProps = { freeCount: number; lockedCount: number; onClose: () => void; children: ReactNode };

export function PickerDialog({ freeCount, lockedCount, onClose, children }: PickerDialogProps) {
  return (
    <Dialog open onOpenChange={(isOpen) => !isOpen && onClose()}>
      <DialogContent className="max-h-[85svh] overflow-y-auto overscroll-contain">
        <DialogTitle>{freeCount > 0 ? `Alterar ${daysCount(freeCount)}` : "Dia travado"}</DialogTitle>
        <DialogDescription>
          {freeCount > 0 && "Escolha o que fica nos dias selecionados."}
          {lockedCount > 0 && ` Fora do vínculo ou do setor, não muda: ${daysCount(lockedCount)}.`}
        </DialogDescription>
        {children}
      </DialogContent>
    </Dialog>
  );
}
