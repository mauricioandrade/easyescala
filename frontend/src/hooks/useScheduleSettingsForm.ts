import { useForm, type UseFormRegister } from "react-hook-form";
import { toast } from "sonner";
import type { Versioned } from "@/services/apiClient";
import type { ScheduleSettings } from "@/types/schedule";
import { errorMessage } from "@/utils/apiErrors";
import { useSaveScheduleSettings } from "./useScheduleSettings";

export type ScheduleSettingsForm = {
  register: UseFormRegister<ScheduleSettings>;
  onSubmit: () => Promise<void>;
  isPending: boolean;
  serverError?: string;
};

export function useScheduleSettingsForm(current: Versioned<ScheduleSettings>): ScheduleSettingsForm {
  const form = useForm<ScheduleSettings>({ defaultValues: current.data });
  const save = useSaveScheduleSettings();
  const onSubmit = form.handleSubmit((settings) => save.mutate(
    { settings, etag: current.etag ?? "" },
    { onSuccess: () => toast.success("Configurações da escala salvas.") },
  ));
  return {
    register: form.register,
    onSubmit,
    isPending: save.isPending,
    serverError: save.error ? errorMessage(save.error) : undefined,
  };
}
