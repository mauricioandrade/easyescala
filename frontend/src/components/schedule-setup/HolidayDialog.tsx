import { useState } from "react";
import { FormDialog } from "../structure/FormDialog";
import { HolidayForm } from "./HolidayForm";

const HEADING = {
  title: "Novo feriado",
  description: "Cadastre os feriados estaduais e municipais desta unidade. Os nacionais já estão na lista.",
};

export function HolidayDialog({ establishmentId }: { establishmentId: string }) {
  const [isOpen, setIsOpen] = useState(false);
  return (
    <FormDialog open={isOpen} onOpenChange={setIsOpen} trigger={{ label: "Novo feriado", variant: "default" }}
      heading={HEADING}>
      <HolidayForm establishmentId={establishmentId} onDone={() => setIsOpen(false)} />
    </FormDialog>
  );
}
