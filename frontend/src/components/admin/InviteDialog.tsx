import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogTitle } from "@/components/ui/dialog";
import { useInviteForm } from "@/hooks/useInviteForm";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { TextField } from "../TextField";

export function InviteDialog() {
  const [isOpen, setIsOpen] = useState(false);
  const { register, errors, onSubmit, isPending, serverError, reset } = useInviteForm(() => setIsOpen(false));
  const changeOpen = (open: boolean) => {
    if (!open) reset();
    setIsOpen(open);
  };
  return (
    <Dialog open={isOpen} onOpenChange={changeOpen}>
      <Button onClick={() => changeOpen(true)}>Convidar admin</Button>
      <DialogContent>
        <DialogTitle>Convidar administrador</DialogTitle>
        <DialogDescription>A pessoa recebe um e-mail com um link válido por 72 horas.</DialogDescription>
        <form noValidate onSubmit={onSubmit} className="grid gap-4">
          <FormAlert message={serverError} />
          <TextField id="invite-name" label="Nome" autoComplete="off" registration={register("name")}
            error={errors.name?.message} />
          <TextField id="invite-email" label="E-mail" type="email" autoComplete="off" registration={register("email")}
            error={errors.email?.message} />
          <SubmitButton label="Enviar convite" pendingLabel="Enviando…" isPending={isPending} />
        </form>
      </DialogContent>
    </Dialog>
  );
}
