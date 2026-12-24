import type { FieldErrors, UseFormRegister } from "react-hook-form";
import { TableCell, TableHead, TableRow } from "@/components/ui/table";
import type { Shift } from "@/types/schedule";
import { COVERAGE_DAYS, type CoverageValues } from "@/utils/coverageRules";
import { PeopleInput } from "./PeopleInput";

type CoverageRowProps = {
  shift: Shift;
  index: number;
  register: UseFormRegister<CoverageValues>;
  errors?: FieldErrors<CoverageValues["rows"][number]>;
};

export function CoverageRow({ shift, index, register, errors }: CoverageRowProps) {
  return (
    <TableRow>
      <TableHead scope="row">{shift.code} · {shift.name}</TableHead>
      {COVERAGE_DAYS.map((day) => (
        <TableCell key={day.key} className="align-top whitespace-normal">
          <PeopleInput label={`${shift.code}, ${day.label.toLowerCase()}`} error={errors?.[day.key]?.message}
            registration={register(`rows.${index}.${day.key}`)} />
        </TableCell>
      ))}
    </TableRow>
  );
}
