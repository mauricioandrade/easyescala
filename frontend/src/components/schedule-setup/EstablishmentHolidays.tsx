import { useId, useState } from "react";
import type { Establishment } from "@/types/structure";
import { holidayYearOptions } from "@/utils/holidayRules";
import { HolidayDialog } from "./HolidayDialog";
import { HolidayList } from "./HolidayList";
import { LabeledSelect } from "./LabeledSelect";

export function EstablishmentHolidays({ establishments }: { establishments: Establishment[] }) {
  const id = useId();
  const [currentYear] = useState(() => new Date().getFullYear());
  const [year, setYear] = useState(currentYear);
  const [chosenId, setChosenId] = useState("");
  const establishmentId = chosenId || (establishments[0]?.id ?? "");
  const options = establishments.map((item) => ({ value: item.id, label: item.name }));
  return (
    <div className="grid gap-4">
      <div className="flex flex-wrap items-end gap-3">
        <LabeledSelect id={`${id}-unit`} label="Unidade" value={establishmentId} options={options}
          onChange={setChosenId} />
        <LabeledSelect id={`${id}-year`} label="Ano" value={String(year)} options={holidayYearOptions(currentYear)}
          onChange={(value) => setYear(Number(value))} />
        <HolidayDialog establishmentId={establishmentId} />
      </div>
      <HolidayList establishmentId={establishmentId} year={year} />
    </div>
  );
}
