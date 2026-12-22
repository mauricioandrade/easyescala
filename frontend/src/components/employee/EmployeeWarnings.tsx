import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import type { EmployeeWarning } from "@/types/employee";

type EmployeeWarningsProps = { warnings: EmployeeWarning[] };

export function EmployeeWarnings({ warnings }: EmployeeWarningsProps) {
  if (warnings.length === 0) return null;
  return (
    <Alert role="status" className="border-amber-300 bg-amber-50 text-amber-950">
      <AlertTitle>Confira antes de montar a escala</AlertTitle>
      <AlertDescription>
        <ul className="grid gap-2">
          {warnings.map((warning) => (
            <li key={warning.code}>
              <p>{warning.message}</p>
              <p className="text-xs">Fonte: {warning.legalSource}</p>
            </li>
          ))}
        </ul>
        <p className="mt-2 text-xs">É só um aviso: o cadastro foi salvo e pode ser ajustado quando quiser.</p>
      </AlertDescription>
    </Alert>
  );
}
