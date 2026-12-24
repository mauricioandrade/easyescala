import { zodResolver } from "@hookform/resolvers/zod";
import { useFieldArray, useForm, type UseFormReturn, useWatch } from "react-hook-form";
import { toast } from "sonner";
import type { AssignmentPreview, PatternAssignment, PatternAssignmentInput } from "@/types/employeeSchedule";
import type { SchedulePattern } from "@/types/schedule";
import { errorMessage } from "@/utils/apiErrors";
import {
  ASSIGNMENT_FIELDS, assignmentDefaults, assignmentSchema, type AssignmentValues, patternDays, toAssignmentInput,
} from "@/utils/assignmentRules";
import { applyValidationErrors, hasValidationErrors } from "@/utils/fieldErrors";
import type { FormState } from "./formState";
import { useAssignPattern, usePreviewAssignment } from "./usePatternAssignment";

type AssignmentSource = { employeeId: string; patterns: SchedulePattern[]; current?: PatternAssignment };

type PatternChoice = { dayIds: string[]; anchorDate: string; selectPattern: (patternId: string) => void };

export type AssignmentForm = FormState<AssignmentValues> & PatternChoice & {
  preview: { data?: AssignmentPreview; isPending: boolean; show: () => void; clear: () => void };
};

export function usePatternAssignmentForm(
  { employeeId, patterns, current }: AssignmentSource, onDone: () => void,
): AssignmentForm {
  const form = useForm<AssignmentValues>({
    resolver: zodResolver(assignmentSchema), defaultValues: assignmentDefaults(patterns, current),
  });
  const { inputOf, ...choice } = usePatternChoice(form, patterns);
  const assign = useAssignPattern(employeeId);
  const preview = usePreviewAssignment(employeeId);
  const onError = (error: Error) => applyValidationErrors(error, form.setError, ASSIGNMENT_FIELDS);
  const onSuccess = () => {
    toast.success("Padrão atribuído.");
    onDone();
  };
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit: form.handleSubmit((values) => assign.mutate(inputOf(values), { onSuccess, onError })),
    isPending: assign.isPending,
    serverError: serverError(assign.error ?? preview.error),
    ...choice,
    preview: {
      data: preview.data, isPending: preview.isPending, clear: preview.reset,
      show: () => void form.handleSubmit((values) => preview.mutate(inputOf(values), { onError }))(),
    },
  };
}

function usePatternChoice(form: UseFormReturn<AssignmentValues>, patterns: SchedulePattern[]):
  PatternChoice & { inputOf: (values: AssignmentValues) => PatternAssignmentInput } {
  const days = useFieldArray({ control: form.control, name: "days" });
  const anchorDate = useWatch({ control: form.control, name: "anchorDate" });
  const findPattern = (patternId: string) => patterns.find(({ id }) => id === patternId);
  return {
    dayIds: days.fields.map(({ id }) => id),
    anchorDate,
    selectPattern: (patternId) => days.replace(patternDays(findPattern(patternId))),
    inputOf: (values) => toAssignmentInput(values, findPattern(values.patternId)),
  };
}

function serverError(error: Error | null): string | undefined {
  return error && !hasValidationErrors(error, ASSIGNMENT_FIELDS) ? errorMessage(error) : undefined;
}
