import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { toast } from "sonner";
import { errorMessage, messageForType } from "@/utils/apiErrors";
import { applyValidationErrors, hasValidationErrors } from "@/utils/fieldErrors";
import { applyServerFieldErrors } from "@/utils/formErrors";
import { HOLIDAY_DEFAULTS, HOLIDAY_FIELDS, holidaySchema, type HolidayValues } from "@/utils/holidayRules";
import type { FormState } from "./formState";
import { useCreateHoliday } from "./useHolidays";

const DATE_PROBLEMS = ["holiday-exists", "national-holiday"];
const DATE_RULES = DATE_PROBLEMS.map((type) => ({ type, field: "date" as const }));

function serverError(error: Error | null): string | undefined {
  if (!error) return undefined;
  const isFieldProblem = DATE_PROBLEMS.some((type) => messageForType(error, type))
    || hasValidationErrors(error, HOLIDAY_FIELDS);
  return isFieldProblem ? undefined : errorMessage(error);
}

export function useHolidayForm(establishmentId: string, onDone: () => void): FormState<HolidayValues> {
  const form = useForm<HolidayValues>({ resolver: zodResolver(holidaySchema), defaultValues: HOLIDAY_DEFAULTS });
  const create = useCreateHoliday();
  const onSubmit = form.handleSubmit((values) => create.mutate({ establishmentId, ...values }, {
    onSuccess: (saved) => {
      toast.success(`Feriado ${saved.name} salvo.`);
      onDone();
    },
    onError: (error) => {
      if (!applyServerFieldErrors(error, form.setError, DATE_RULES)) {
        applyValidationErrors(error, form.setError, HOLIDAY_FIELDS);
      }
    },
  }));
  return {
    register: form.register,
    errors: form.formState.errors,
    onSubmit,
    isPending: create.isPending,
    serverError: serverError(create.error),
  };
}
