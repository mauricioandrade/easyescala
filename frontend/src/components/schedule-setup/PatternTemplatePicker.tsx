import { useId, useState } from "react";
import { Button } from "@/components/ui/button";
import { usePatternTemplates } from "@/hooks/usePatterns";
import type { PatternTemplate, Shift } from "@/types/schedule";
import { shiftSelectOptions } from "@/utils/patternRules";
import { LabeledSelect } from "./LabeledSelect";

const AGREEMENT_NOTE = "A CLT não regula turnos de 24 h: em geral, esta escala só é aceita com acordo ou convenção "
  + "coletiva. Isto é uma orientação, não parecer jurídico.";

type PatternTemplatePickerProps = { shifts: Shift[]; onApply: (template: PatternTemplate, shiftId: string) => void };

export function PatternTemplatePicker({ shifts, onApply }: PatternTemplatePickerProps) {
  const id = useId();
  const templates = usePatternTemplates().data ?? [];
  const [templateKey, setTemplateKey] = useState("");
  const [chosenShift, setChosenShift] = useState("");
  const shiftId = chosenShift || (shifts[0]?.id ?? "");
  const template = templates.find((candidate) => candidate.key === templateKey);
  const options = templates.map(({ key, name }) => ({ value: key, label: name }));
  return (
    <fieldset className="grid gap-3 rounded-lg border p-3">
      <legend className="px-1 text-sm font-medium">A partir de um modelo</legend>
      <div className="grid grid-cols-2 gap-3">
        <LabeledSelect id={`${id}-template`} label="Modelo" value={templateKey} onChange={setTemplateKey}
          options={[{ value: "", label: "Escolha" }, ...options]} />
        <LabeledSelect id={`${id}-shift`} label="Turno do modelo" value={shiftId} onChange={setChosenShift}
          options={shiftSelectOptions(shifts)} />
      </div>
      {template?.requiresAgreement && <p className="text-sm text-muted-foreground">{AGREEMENT_NOTE}</p>}
      <Button type="button" variant="outline" size="sm" disabled={!template || !shiftId}
        onClick={() => template && onApply(template, shiftId)}>
        Usar modelo
      </Button>
    </fieldset>
  );
}
