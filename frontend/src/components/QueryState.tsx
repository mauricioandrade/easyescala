import type { ReactNode } from "react";
import { ProblemAlert } from "./ProblemAlert";

type QueryStateProps = {
  isPending: boolean;
  error: unknown;
  isEmpty: boolean;
  emptyMessage: ReactNode;
  onRetry: () => void;
  children: ReactNode;
};

export function QueryState({ isPending, error, isEmpty, emptyMessage, onRetry, children }: QueryStateProps) {
  if (isPending) return <p role="status" className="py-6 text-sm text-muted-foreground">Carregando…</p>;
  if (error) return <ProblemAlert error={error} title="Não foi possível carregar" onRetry={onRetry} />;
  if (isEmpty) return <div className="py-6 text-sm text-muted-foreground">{emptyMessage}</div>;
  return <>{children}</>;
}
