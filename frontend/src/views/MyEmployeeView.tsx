import { QueryState } from "@/components/QueryState";
import { MyEmployeeCard } from "@/components/me/MyEmployeeCard";
import { ScheduleNotice } from "@/components/me/ScheduleNotice";
import { useMyEmployee } from "@/hooks/useMyEmployee";

const NOT_LINKED = "Você ainda não está ligado a um cadastro de funcionário. Fale com o administrador da empresa.";

export function MyEmployeeView() {
  const myEmployee = useMyEmployee();
  return (
    <section className="grid gap-4">
      <h1 className="text-2xl font-semibold">Meus dados</h1>
      <QueryState isPending={myEmployee.isPending} error={myEmployee.error} isEmpty={!myEmployee.data}
        emptyMessage={NOT_LINKED} onRetry={() => void myEmployee.refetch()}>
        {myEmployee.data && <MyEmployeeCard employee={myEmployee.data} />}
        <ScheduleNotice />
      </QueryState>
    </section>
  );
}
