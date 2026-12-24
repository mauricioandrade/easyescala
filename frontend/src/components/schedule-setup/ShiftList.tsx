import type { Shift } from "@/types/schedule";
import { shiftHours } from "@/utils/shiftRules";
import { type Column, DataTable } from "../DataTable";
import { ArchiveButton } from "./ArchiveButton";
import { ShiftDialog } from "./ShiftDialog";

type ShiftListProps = { shifts: Shift[]; onToggleArchive: (shift: Shift) => void };

function columns(onToggleArchive: (shift: Shift) => void): Column<Shift>[] {
  return [
    { key: "code", header: "Código", render: (shift) => <span className="font-medium">{shift.code}</span> },
    { key: "name", header: "Nome", render: (shift) => shift.name },
    { key: "hours", header: "Horário", render: (shift) => shiftHours(shift.start, shift.end) },
    { key: "sunday", header: "Domingo e feriado", render: (shift) =>
      shift.sundayStart && shift.sundayEnd ? shiftHours(shift.sundayStart, shift.sundayEnd) : "Igual" },
    { key: "break", header: "Intervalo", render: (shift) => `${shift.breakMinutes} min` },
    { key: "slots", header: "Café", render: (shift) => shift.breakSlots.join(", ") || "—" },
    { key: "actions", header: "Ações", render: (shift) => (
      <div className="flex gap-2">
        {!shift.archived && <ShiftDialog shift={shift} />}
        <ArchiveButton itemName={`turno ${shift.code}`} archived={shift.archived}
          onClick={() => onToggleArchive(shift)} />
      </div>
    ) },
  ];
}

export function ShiftList({ shifts, onToggleArchive }: ShiftListProps) {
  return <DataTable caption="Turnos" columns={columns(onToggleArchive)} rows={shifts} getRowId={(shift) => shift.id} />;
}
