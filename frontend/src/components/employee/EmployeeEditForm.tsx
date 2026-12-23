import { useEditEmployeeForm } from "@/hooks/useEmployeeForm";
import type { Versioned } from "@/services/apiClient";
import type { EmployeeDetail } from "@/types/employee";
import { EmployeeFields } from "./EmployeeFields";
import { EmployeeForm } from "./EmployeeForm";

export function EmployeeEditForm({ employee }: { employee: Versioned<EmployeeDetail> }) {
  const state = useEditEmployeeForm(employee);
  return (
    <EmployeeForm state={state}>
      <EmployeeFields register={state.register} errors={state.errors} cpfRegistration={state.cpfRegistration} />
    </EmployeeForm>
  );
}
