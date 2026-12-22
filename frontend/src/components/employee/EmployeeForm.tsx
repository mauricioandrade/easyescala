import type { BaseSyntheticEvent, ReactNode } from "react";
import { Link } from "react-router";
import { employeePath } from "@/utils/sessionRoutes";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";

type EmployeeFormProps = {
  state: {
    onSubmit: (event?: BaseSyntheticEvent) => Promise<void>;
    isPending: boolean;
    serverError?: string;
    dismissedEmployeeId?: string;
  };
  children: ReactNode;
};

export function EmployeeForm({ state, children }: EmployeeFormProps) {
  return (
    <form noValidate onSubmit={state.onSubmit} className="grid max-w-xl gap-4">
      <FormAlert message={state.serverError} />
      {state.dismissedEmployeeId && (
        <Link to={employeePath(state.dismissedEmployeeId)} className="text-sm font-medium text-primary underline">
          Abrir o cadastro do funcionário desligado
        </Link>
      )}
      {children}
      <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={state.isPending} />
    </form>
  );
}
