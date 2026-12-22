import { useState } from "react";
import { toast } from "sonner";
import type { Versioned } from "@/services/apiClient";
import type { EmployeeDetail } from "@/types/employee";
import { errorMessage } from "@/utils/apiErrors";
import { useEmployeeMutation } from "./useEmployees";

export type EmployeeCancel = {
  isOpen: boolean;
  open: () => void;
  close: () => void;
  confirm: () => void;
  isPending: boolean;
};

export function useEmployeeCancel(send: () => Promise<Versioned<EmployeeDetail>>, success: string): EmployeeCancel {
  const [isOpen, setIsOpen] = useState(false);
  const mutation = useEmployeeMutation(send);
  const close = () => setIsOpen(false);
  const confirm = () => mutation.mutate(undefined, {
    onSuccess: () => toast.success(success),
    onError: (error) => toast.error(errorMessage(error)),
    onSettled: close,
  });
  return { isOpen, open: () => setIsOpen(true), close, confirm, isPending: mutation.isPending };
}
