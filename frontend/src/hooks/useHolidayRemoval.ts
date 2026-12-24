import { toast } from "sonner";
import type { Holiday } from "@/types/schedule";
import { type ConfirmAction, useConfirmAction } from "./useConfirmAction";
import { useDeleteHoliday } from "./useHolidays";

export type HolidayRemoval = {
  confirm: ConfirmAction<Holiday>;
  remove: () => void;
  isPending: boolean;
  error: Error | null;
};

export function useHolidayRemoval(): HolidayRemoval {
  const confirm = useConfirmAction<Holiday>();
  const mutation = useDeleteHoliday();
  const remove = () => {
    if (!confirm.target?.id) return;
    const { name } = confirm.target;
    mutation.mutate(confirm.target.id, {
      onSuccess: () => toast.success(`Feriado ${name} removido.`),
      onSettled: confirm.close,
    });
  };
  return { confirm, remove, isPending: mutation.isPending, error: mutation.error };
}
