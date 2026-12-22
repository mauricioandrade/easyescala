export type EmployeeStatus = "ACTIVE" | "FUTURE_ADMISSION" | "DISMISSED";
export type AppAccess = "NONE" | "INVITED" | "ACTIVE" | "INACTIVE";
export type EmployeeListStatus = "CURRENT" | "DISMISSED";

export type Ref = { id: string; name: string };
export type DepartmentRef = Ref & { establishmentId: string; establishmentName: string };

export type EmployeeSummary = {
  id: string;
  name: string;
  maskedCpf: string;
  jobTitle: string;
  department?: Ref | null;
  establishment?: Ref | null;
  status: EmployeeStatus;
  scheduledDismissalDate?: string | null;
  appAccess: AppAccess;
};

export type EmployeeWarning = { code: string; severity: string; message: string; legalSource: string };

export type EmployeeHistory = {
  assignments: { id: string; department: DepartmentRef; startDate: string }[];
  employments: { admissionDate: string; dismissalDate?: string | null }[];
};

export type EmployeeInput = {
  name: string;
  cpf: string;
  email?: string;
  jobTitle: string;
  admissionDate: string;
  weeklyContractHours: number;
  unhealthy: boolean;
  hypersufficient: boolean;
};

export type NewEmployee = EmployeeInput & { departmentId: string; sendInvitation: boolean };

export type EmployeeDetail = Omit<EmployeeInput, "email"> & {
  id: string;
  email?: string | null;
  status: EmployeeStatus;
  scheduledDismissalDate?: string | null;
  department: DepartmentRef;
  pendingTransfer?: { id: string; department: DepartmentRef; startDate: string } | null;
  appAccess: AppAccess;
  readOnly: boolean;
  history: EmployeeHistory;
  warnings: EmployeeWarning[];
};

export type EmployeeFilter = {
  q?: string;
  establishmentId?: string;
  departmentId?: string;
  status: EmployeeListStatus;
  page: number;
};

export type TransferInput = { departmentId: string; startDate: string };
export type DismissalInput = { dismissalDate: string };
export type ReadmissionInput = { admissionDate: string; departmentId: string };
