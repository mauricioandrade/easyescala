import { toast } from "sonner";
import { archiveShift, reactivateShift } from "@/services/shiftService";
import type { Shift } from "@/types/schedule";
import { useShiftMutation } from "./useShifts";

export type ShiftActions = {
  toggleArchive: (shift: Shift) => void;
  isPending: boolean;
  error: Error | null;
};

export function useShiftActions(): ShiftActions {
  const mutation = useShiftMutation((shift: Shift) =>
    shift.archived ? reactivateShift(shift.id) : archiveShift(shift.id));
  const toggleArchive = (shift: Shift) => mutation.mutate(shift, {
    onSuccess: (saved) => toast.success(`Turno ${saved.code} ${saved.archived ? "arquivado" : "reativado"}.`),
  });
  return { toggleArchive, isPending: mutation.isPending, error: mutation.error };
}
