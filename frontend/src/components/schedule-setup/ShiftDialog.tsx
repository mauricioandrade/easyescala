import { useId, useState } from "react";
import { useShiftForm } from "@/hooks/useShiftForm";
import type { Shift } from "@/types/schedule";
import { FormAlert } from "../FormAlert";
import { FormDialog } from "../structure/FormDialog";
import { SubmitButton } from "../SubmitButton";
import { ShiftFields } from "./ShiftFields";

const DESCRIPTION = "Fim antes do início significa que o turno termina no dia seguinte; fim igual ao início, um turno de 24 h. "
  + "O café é tirado num dos horários informados, com a duração do intervalo.";

export function ShiftDialog({ shift }: { shift?: Shift }) {
  const id = useId();
  const [isOpen, setIsOpen] = useState(false);
  const form = useShiftForm(shift, () => setIsOpen(false));
  const changeOpen = (open: boolean) => {
    if (open) form.reset();
    setIsOpen(open);
  };
  const trigger = shift
    ? { label: "Editar", ariaLabel: `Editar turno ${shift.code}`, variant: "outline" as const }
    : { label: "Novo turno", variant: "default" as const };
  return (
    <FormDialog open={isOpen} onOpenChange={changeOpen} trigger={trigger}
      heading={{ title: shift ? `Editar turno ${shift.code}` : "Novo turno", description: DESCRIPTION }}>
      <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
        <FormAlert message={form.serverError} />
        <ShiftFields id={id} register={form.register} errors={form.errors} />
        <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={form.isPending} />
      </form>
    </FormDialog>
  );
}
