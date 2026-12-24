import { useSearchParams } from "react-router";
import { currentMonth, isMonth } from "@/utils/scheduleMonth";

type ScheduleSelection = {
  departmentId: string;
  month: string;
  selectDepartment: (departmentId: string) => void;
  selectMonth: (month: string) => void;
};

export function useScheduleSelection(): ScheduleSelection {
  const [params, setParams] = useSearchParams();
  const requested = params.get("mes") ?? "";
  const change = (key: string, value: string) => {
    const next = new URLSearchParams(params);
    if (value) next.set(key, value);
    else next.delete(key);
    setParams(next);
  };
  return {
    departmentId: params.get("setor") ?? "",
    month: isMonth(requested) ? requested : currentMonth(),
    selectDepartment: (departmentId) => change("setor", departmentId),
    selectMonth: (month) => change("mes", month),
  };
}
