import { useState } from "react";
import type { SchedulePattern, Shift } from "@/types/schedule";
import { FormDialog } from "../structure/FormDialog";
import { PatternEditor } from "./PatternEditor";

const DESCRIPTION = "O padrão é um ciclo que se repete: escolha o turno ou a folga de cada dia. "
  + "As folgas fixas de cada pessoa são ajustadas no cadastro do funcionário.";

export function PatternDialog({ pattern, shifts }: { pattern?: SchedulePattern; shifts: Shift[] }) {
  const [isOpen, setIsOpen] = useState(false);
  const trigger = pattern
    ? { label: "Editar", ariaLabel: `Editar padrão ${pattern.name}`, variant: "outline" as const }
    : { label: "Novo padrão", variant: "default" as const };
  return (
    <FormDialog open={isOpen} onOpenChange={setIsOpen} trigger={trigger}
      heading={{ title: pattern ? `Editar padrão ${pattern.name}` : "Novo padrão", description: DESCRIPTION }}>
      <PatternEditor pattern={pattern} shifts={shifts} onDone={() => setIsOpen(false)} />
    </FormDialog>
  );
}
