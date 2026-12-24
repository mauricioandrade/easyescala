import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import type { HolidayOpening } from "@/types/employeeSchedule";
import { errorMessage } from "@/utils/apiErrors";
import { applyValidationErrors, hasValidationErrors } from "@/utils/fieldErrors";
import {
  OPENING_FIELDS, openingDefaults, openingSchema, type OpeningValues, toOpening,
} from "@/utils/holidayBalanceRules";
import type { CommandFormState } from "./useEmployeeCommandForm";
import { useSaveHolidayOpening } from "./useHolidayBalance";

type OpeningSource = { employeeId: string; opening: HolidayOpening | null };

export function useHolidayOpeningForm({ employeeId, opening }: OpeningSource, onDone: () => void):
  CommandFormState<OpeningValues> {
  const form = useForm<OpeningValues>({
    resolver: zodResolver(openingSchema), defaultValues: openingDefaults(opening),
  });
  const save = useSaveHolidayOpening(employeeId);
  const onSubmit = form.handleSubmit((values) => save.mutate(toOpening(values), {
    onSuccess: () => {
      toast.success("Saldo inicial salvo.");
      onDone();
    },
    onError: (error) => applyValidationErrors(error, form.setError, OPENING_FIELDS),
  }));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: save.isPending,
    serverError: save.error && !hasValidationErrors(save.error, OPENING_FIELDS) ? errorMessage(save.error) : undefined,
    reset: () => {
      form.reset(openingDefaults(opening));
      save.reset();
    },
  };
}
