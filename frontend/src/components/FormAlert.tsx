import { Alert, AlertDescription } from "@/components/ui/alert";

type FormAlertProps = {
  message?: string;
  variant?: "default" | "destructive";
};

export function FormAlert({ message, variant = "destructive" }: FormAlertProps) {
  if (!message) return null;
  return (
    <Alert variant={variant} role={variant === "destructive" ? "alert" : "status"}>
      <AlertDescription>{message}</AlertDescription>
    </Alert>
  );
}
