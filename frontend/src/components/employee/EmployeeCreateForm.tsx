import { useCreateEmployeeForm } from "@/hooks/useEmployeeForm";
import type { DepartmentOption } from "@/types/structure";
import { EmployeeFields } from "./EmployeeFields";
import { EmployeeForm } from "./EmployeeForm";
import { NewEmployeeFields } from "./NewEmployeeFields";

export function EmployeeCreateForm({ departments }: { departments: DepartmentOption[] }) {
  const state = useCreateEmployeeForm(departments.map((department) => department.id));
  return (
    <EmployeeForm state={state}>
      <EmployeeFields register={state.register} errors={state.errors} cpfRegistration={state.cpfRegistration} />
      <NewEmployeeFields departments={departments} register={state.register} errors={state.errors}
        hasEmail={state.hasEmail} />
    </EmployeeForm>
  );
}
