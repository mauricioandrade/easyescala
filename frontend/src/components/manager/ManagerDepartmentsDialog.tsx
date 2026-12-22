import { useId, useState } from "react";
import { useManagerDepartments } from "@/hooks/useManagerDepartments";
import type { Member } from "@/types/admin";
import { FormAlert } from "../FormAlert";
import { FormDialog } from "../structure/FormDialog";
import { SubmitButton } from "../SubmitButton";
import { DepartmentCheckboxList } from "./DepartmentCheckboxList";

export function ManagerDepartmentsDialog({ manager }: { manager: Member }) {
  const id = useId();
  const [isOpen, setIsOpen] = useState(false);
  const form = useManagerDepartments(manager, () => setIsOpen(false));
  const changeOpen = (open: boolean) => {
    if (open) form.reset();
    setIsOpen(open);
  };
  return (
    <FormDialog open={isOpen} onOpenChange={changeOpen}
      trigger={{ label: "Setores", ariaLabel: `Editar setores de ${manager.name}`, variant: "outline" }}
      heading={{ title: `Setores de ${manager.name}`, description: "A mudança vale a partir do próximo acesso." }}>
      <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
        <FormAlert message={form.serverError} />
        <DepartmentCheckboxList id={`${id}-departments`} registration={form.register("departmentIds")}
          error={form.errors.departmentIds?.message} />
        <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={form.isPending} />
      </form>
    </FormDialog>
  );
}
