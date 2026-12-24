import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import type { Shift } from "@/types/schedule";
import { shiftDefaults, shiftSchema, toShiftInput, type ShiftValues } from "@/utils/shiftRules";
import type { FormState } from "./formState";
import { showShiftErrors, shiftServerError } from "./shiftFormErrors";
import { useSaveShift } from "./useShifts";

export function useShiftForm(shift: Shift | undefined, onDone: () => void):
  FormState<ShiftValues> & { reset: () => void } {
  const form = useForm<ShiftValues>({ resolver: zodResolver(shiftSchema), defaultValues: shiftDefaults(shift) });
  const save = useSaveShift();
  const onSubmit = form.handleSubmit((values) => save.mutate({ shift, input: toShiftInput(values) }, {
    onSuccess: (saved) => {
      toast.success(`Turno ${saved.code} salvo.`);
      onDone();
    },
    onError: (error) => showShiftErrors(error, form.setError),
  }));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: save.isPending,
    serverError: shiftServerError(save.error),
    reset: () => {
      form.reset(shiftDefaults(shift));
      save.reset();
    },
  };
}
