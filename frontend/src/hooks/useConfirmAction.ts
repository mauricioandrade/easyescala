import { useState } from "react";

export type ConfirmAction<T> = {
  target: T | null;
  ask: (target: T) => void;
  close: () => void;
};

export function useConfirmAction<T>(): ConfirmAction<T> {
  const [target, setTarget] = useState<T | null>(null);
  return { target, ask: setTarget, close: () => setTarget(null) };
}
