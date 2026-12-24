import { useState } from "react";
import { toast } from "sonner";
import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { useRegenerateSchedule, useReloadSchedule } from "./useScheduleEdit";

type RegenerateDialogState = {
  isOpen: boolean;
  chosen: string[];
  isPending: boolean;
  error: Error | null;
  choose: (employeeIds: string[]) => void;
  changeOpen: (open: boolean) => void;
  confirm: () => void;
  reload: () => void;
};

export function useRegenerateDialog(schedule: Versioned<ScheduleGrid>): RegenerateDialogState {
  const [isOpen, setIsOpen] = useState(false);
  const [chosen, setChosen] = useState<string[]>([]);
  const regenerate = useRegenerateSchedule(schedule);
  const reloadSchedule = useReloadSchedule(schedule);
  const changeOpen = (open: boolean) => {
    setChosen([]);
    regenerate.reset();
    setIsOpen(open);
  };
  const onSuccess = () => {
    toast.success("Funcionários regerados.");
    changeOpen(false);
  };
  const reload = () => {
    reloadSchedule();
    regenerate.reset();
  };
  return {
    isOpen, chosen, isPending: regenerate.isPending, error: regenerate.error, choose: setChosen, changeOpen, reload,
    confirm: () => regenerate.mutate(chosen, { onSuccess }),
  };
}
