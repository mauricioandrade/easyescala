import type { FallbackProps } from "react-error-boundary";
import { ProblemAlert } from "./ProblemAlert";

export function ViewErrorFallback({ error, resetErrorBoundary }: FallbackProps) {
  return <ProblemAlert error={error} title="Esta tela encontrou um erro" onRetry={resetErrorBoundary} />;
}
