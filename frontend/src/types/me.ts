import type { EmployeeStatus, Ref } from "./employee";

export type MyEmployee = {
  name: string;
  jobTitle: string;
  department?: Ref | null;
  establishment?: Ref | null;
  status: EmployeeStatus;
};
