import { StatusBadge } from "@/components/StatusBadge";
import type { MyEmployee } from "@/types/me";
import { DetailField } from "@/components/DetailField";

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
        <DetailField label="Cargo" value={employee.jobTitle} />
        <DetailField label="Setor" value={employee.department?.name} />
        <DetailField label="Unidade" value={employee.establishment?.name} />
      </dl>
    </div>
  );
}
