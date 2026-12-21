import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { errorMessage } from "@/utils/apiErrors";

type ProblemAlertProps = {
  error: unknown;
  title?: string;
  onRetry?: () => void;
};

export function ProblemAlert({ error, title = "Não foi possível concluir", onRetry }: ProblemAlertProps) {
  return (
    <Alert variant="destructive">
      <AlertTitle>{title}</AlertTitle>
      <AlertDescription>{errorMessage(error)}</AlertDescription>
      {onRetry && (
        <Button variant="outline" size="sm" className="mt-2 w-fit" onClick={onRetry}>
          Tentar de novo
        </Button>
      )}
    </Alert>
  );
}
