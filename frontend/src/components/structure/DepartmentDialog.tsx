import { useId, useState } from "react";
import { type DepartmentTarget, useDepartmentForm } from "@/hooks/useDepartmentForm";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { TextField } from "../TextField";
import { FormDialog } from "./FormDialog";

type DepartmentDialogProps = { target: DepartmentTarget; establishmentName: string };

export function DepartmentDialog({ target, establishmentName }: DepartmentDialogProps) {
  const id = useId();
  const [isOpen, setIsOpen] = useState(false);
  const form = useDepartmentForm(target, () => setIsOpen(false));
  const changeOpen = (open: boolean) => {
    if (open) form.reset();
    setIsOpen(open);
  };
  const department = target.department;
  const trigger = department
    ? { label: "Renomear", ariaLabel: `Renomear ${department.name}`, variant: "outline" as const }
    : { label: "Novo setor", ariaLabel: `Novo setor em ${establishmentName}`, variant: "outline" as const };
  return (
    <FormDialog open={isOpen} onOpenChange={changeOpen} trigger={trigger}
      heading={{ title: department ? "Renomear setor" : "Novo setor", description: `Unidade ${establishmentName}.` }}>
      <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
        <FormAlert message={form.serverError} />
        <TextField id={`${id}-name`} label="Nome do setor" registration={form.register("name")}
          error={form.errors.name?.message} />
        <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={form.isPending} />
      </form>
    </FormDialog>
  );
}
