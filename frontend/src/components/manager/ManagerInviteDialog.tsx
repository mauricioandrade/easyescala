import { useId, useState } from "react";
import { useManagerInviteForm } from "@/hooks/useManagerInviteForm";
import { FormAlert } from "../FormAlert";
import { FormDialog } from "../structure/FormDialog";
import { SubmitButton } from "../SubmitButton";
import { TextField } from "../TextField";
import { DepartmentCheckboxList } from "./DepartmentCheckboxList";

const HEADING = {
  title: "Convidar gestor",
  description: "O gestor vê e edita só os setores escolhidos. O link do convite vale por 72 horas.",
};

export function ManagerInviteDialog() {
  const id = useId();
  const [isOpen, setIsOpen] = useState(false);
  const form = useManagerInviteForm(() => setIsOpen(false));
  const changeOpen = (open: boolean) => {
    if (open) form.reset();
    setIsOpen(open);
  };
  return (
    <FormDialog open={isOpen} onOpenChange={changeOpen} trigger={{ label: "Convidar gestor", variant: "default" }}
      heading={HEADING}>
      <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
        <FormAlert message={form.serverError} />
        <TextField id={`${id}-name`} label="Nome" autoComplete="off" registration={form.register("name")}
          error={form.errors.name?.message} />
        <TextField id={`${id}-email`} label="E-mail" type="email" autoComplete="off"
          registration={form.register("email")} error={form.errors.email?.message} />
        <DepartmentCheckboxList id={`${id}-departments`} registration={form.register("departmentIds")}
          error={form.errors.departmentIds?.message} />
        <SubmitButton label="Enviar convite" pendingLabel="Enviando…" isPending={form.isPending} />
      </form>
    </FormDialog>
  );
}
