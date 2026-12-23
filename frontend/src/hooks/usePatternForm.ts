import { zodResolver } from "@hookform/resolvers/zod";
import { useFieldArray, useForm, type UseFormReturn } from "react-hook-form";
import { toast } from "sonner";
import type { PatternTemplate, SchedulePattern } from "@/types/schedule";
import {
  fromTemplate, NEW_DAY, patternDefaults, patternSchema, toPatternInput, type PatternValues,
} from "@/utils/patternRules";
import type { FormState } from "./formState";
import { showStructureErrors, structureServerError } from "./structureFormErrors";
import { useSavePattern } from "./usePatterns";

const SERVER_ERRORS = { nameTakenType: "pattern-name-taken", fields: ["name"] as const };

type PatternDays = {
  dayIds: string[];
  addDay: () => void;
  removeDay: (index: number) => void;
  applyTemplate: (template: PatternTemplate, shiftId: string) => void;
};

export type PatternForm = FormState<PatternValues> & PatternDays;

function usePatternDays(form: UseFormReturn<PatternValues>): PatternDays {
  const days = useFieldArray({ control: form.control, name: "positions" });
  return {
    dayIds: days.fields.map((day) => day.id),
    addDay: () => days.append(NEW_DAY),
    removeDay: (index) => days.remove(index),
    applyTemplate: (template, shiftId) => form.reset(
      fromTemplate(template, shiftId, form.getValues("name")), { keepDefaultValues: true }),
  };
}

export function usePatternForm(pattern: SchedulePattern | undefined, onDone: () => void): PatternForm {
  const form = useForm<PatternValues>({
    resolver: zodResolver(patternSchema), defaultValues: patternDefaults(pattern),
  });
  const { dayIds, addDay, removeDay, applyTemplate } = usePatternDays(form);
  const save = useSavePattern();
  const onSubmit = form.handleSubmit((values) => save.mutate({ pattern, input: toPatternInput(values) }, {
    onSuccess: (saved) => {
      toast.success(`Padrão ${saved.name} salvo.`);
      onDone();
    },
    onError: (error) => showStructureErrors(error, form.setError, SERVER_ERRORS),
  }));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: save.isPending,
    serverError: structureServerError(save.error, SERVER_ERRORS),
    dayIds, addDay, removeDay, applyTemplate,
  };
}
