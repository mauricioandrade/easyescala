import { TriangleAlert } from "lucide-react";
import { cn } from "@/lib/utils";
import { useSubscription } from "@/hooks/useSubscription";

type EmployeeLimitIndicatorProps = {
  isEnabled: boolean;
};

export function EmployeeLimitIndicator({ isEnabled }: EmployeeLimitIndicatorProps) {
  const { data: subscription, isPending, isError } = useSubscription(isEnabled);
  if (!isEnabled || subscription === null) return null;
  if (isError) return <span className="text-muted-foreground">Contagem de funcionários indisponível</span>;
  if (isPending) return <span role="status" className="text-muted-foreground">Carregando funcionários…</span>;
  const isNear = subscription.nearEmployeeLimit;
  return (
    <span role="status" className={cn("flex items-center gap-1", isNear ? "text-amber-700" : "text-muted-foreground")}>
      {isNear && <TriangleAlert aria-hidden="true" className="size-4" />}
      {subscription.activeEmployees} de {subscription.maxActiveEmployees} funcionários
      {isNear && <span>· perto do limite do plano</span>}
    </span>
  );
}
