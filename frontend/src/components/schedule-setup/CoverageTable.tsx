import { Table, TableBody, TableCaption, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { type CoverageSource, useCoverageForm } from "@/hooks/useCoverageForm";
import { COVERAGE_DAYS } from "@/utils/coverageRules";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { CoverageRow } from "./CoverageRow";

export function CoverageTable({ departmentId, shifts, coverage }: CoverageSource) {
  const form = useCoverageForm({ departmentId, shifts, coverage });
  return (
    <form noValidate onSubmit={form.onSubmit} className="grid max-w-2xl gap-4">
      <FormAlert message={form.serverError} />
      <p className="text-sm text-muted-foreground">Quantas pessoas, no mínimo, cada turno precisa ter.</p>
      <Table>
        <TableCaption className="sr-only">Cobertura mínima por turno</TableCaption>
        <TableHeader>
          <TableRow>
            <TableHead scope="col">Turno</TableHead>
            {COVERAGE_DAYS.map((day) => <TableHead key={day.key} scope="col">{day.label}</TableHead>)}
          </TableRow>
        </TableHeader>
        <TableBody>
          {shifts.map((shift, index) => (
            <CoverageRow key={shift.id} shift={shift} index={index} register={form.register}
              errors={form.errors.rows?.[index]} />
          ))}
        </TableBody>
      </Table>
      <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={form.isPending} />
    </form>
  );
}
