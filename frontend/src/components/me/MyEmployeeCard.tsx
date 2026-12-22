import { StatusBadge } from "@/components/StatusBadge";
import type { MyEmployee } from "@/types/me";
import { MyEmployeeField } from "./MyEmployeeField";

type MyEmployeeCardProps = {
  employee: MyEmployee;
};

export function MyEmployeeCard({ employee }: MyEmployeeCardProps) {
  return (
    <div className="grid gap-4 rounded-lg border bg-background p-4">
      <div className="flex flex-wrap items-center gap-2">
        <p className="text-lg font-medium">{employee.name}</p>
        <StatusBadge status={employee.status} />
      </div>
      <dl className="grid gap-3 sm:grid-cols-3">
        <MyEmployeeField label="Cargo" value={employee.jobTitle} />
        <MyEmployeeField label="Setor" value={employee.department?.name} />
        <MyEmployeeField label="Unidade" value={employee.establishment?.name} />
      </dl>
    </div>
  );
}
