import type { Versioned } from "@/services/apiClient";
import {
  type CommandTarget, dismissEmployee, readmitEmployee, transferEmployee,
} from "@/services/employeeCommandService";
import type { EmployeeDetail } from "@/types/employee";
import {
  dismissalSchema, type DismissalValues, readmissionSchema, type ReadmissionValues, transferSchema,
  type TransferValues,
} from "@/utils/employeeCommandRules";
import { type CommandFormState, useEmployeeCommandForm } from "./useEmployeeCommandForm";

export function commandTarget(employee: Versioned<EmployeeDetail>): CommandTarget {
  return { id: employee.data.id, etag: employee.etag ?? "" };
}

export function useTransferForm(employee: Versioned<EmployeeDetail>, onDone: () => void):
  CommandFormState<TransferValues> {
  return useEmployeeCommandForm({
    schema: transferSchema,
    defaults: { departmentId: "", startDate: "" },
    send: (values) => transferEmployee(commandTarget(employee), values),
    success: "Transferência registrada.",
  }, onDone);
}

export function useDismissalForm(employee: Versioned<EmployeeDetail>, onDone: () => void):
  CommandFormState<DismissalValues> {
  return useEmployeeCommandForm({
    schema: dismissalSchema,
    defaults: { dismissalDate: "" },
    send: (values) => dismissEmployee(commandTarget(employee), values),
    success: "Desligamento registrado.",
  }, onDone);
}

export function useReadmissionForm(employee: Versioned<EmployeeDetail>, onDone: () => void):
  CommandFormState<ReadmissionValues> {
  return useEmployeeCommandForm({
    schema: readmissionSchema,
    defaults: { admissionDate: "", departmentId: "" },
    send: (values) => readmitEmployee(commandTarget(employee), values),
    success: "Readmissão registrada.",
  }, onDone);
}
