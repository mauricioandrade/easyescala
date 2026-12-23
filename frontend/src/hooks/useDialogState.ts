import { useState } from "react";

export type DialogState = { isOpen: boolean; close: () => void; change: (open: boolean, onOpen: () => void) => void };

export function useDialogState(): DialogState {
  const [isOpen, setIsOpen] = useState(false);
  return {
    isOpen,
    close: () => setIsOpen(false),
    change: (open, onOpen) => {
      if (open) onOpen();
      setIsOpen(open);
    },
  };
}
