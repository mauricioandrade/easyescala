import { useId, useState } from "react";
import { useEstablishmentForm } from "@/hooks/useEstablishmentForm";
import type { Establishment } from "@/types/structure";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { EstablishmentFields } from "./EstablishmentFields";
import { FormDialog } from "./FormDialog";

type EstablishmentDialogProps = { establishment?: Establishment };

const DESCRIPTION = "A unidade é o local de trabalho, como uma loja ou filial. A UF define os feriados.";

export function EstablishmentDialog({ establishment }: EstablishmentDialogProps) {
  const id = useId();
  const [isOpen, setIsOpen] = useState(false);
  const form = useEstablishmentForm(establishment, () => setIsOpen(false));
  const changeOpen = (open: boolean) => {
    if (open) form.reset();
    setIsOpen(open);
  };
  const trigger = establishment
    ? { label: "Editar", ariaLabel: `Editar ${establishment.name}`, variant: "outline" as const }
    : { label: "Nova unidade", variant: "default" as const };
  return (
    <FormDialog open={isOpen} onOpenChange={changeOpen} trigger={trigger}
      heading={{ title: establishment ? "Editar unidade" : "Nova unidade", description: DESCRIPTION }}>
      <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
        <FormAlert message={form.serverError} />
        <EstablishmentFields id={id} register={form.register} errors={form.errors} />
        <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={form.isPending} />
      </form>
    </FormDialog>
  );
}
