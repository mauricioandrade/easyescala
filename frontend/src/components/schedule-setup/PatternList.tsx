import type { SchedulePattern, Shift } from "@/types/schedule";
import { cycleLength, describeCycle } from "@/utils/patternRules";
import { type Column, DataTable } from "../DataTable";
import { ArchiveButton } from "./ArchiveButton";
import { PatternDialog } from "./PatternDialog";

type PatternListProps = {
  patterns: SchedulePattern[];
  shifts: Shift[];
  onToggleArchive: (pattern: SchedulePattern) => void;
};

function columns({ shifts, onToggleArchive }: Omit<PatternListProps, "patterns">): Column<SchedulePattern>[] {
  return [
    { key: "name", header: "Nome", render: (pattern) => <span className="font-medium">{pattern.name}</span> },
    { key: "length", header: "Ciclo", render: (pattern) => cycleLength(pattern.positions.length) },
    { key: "days", header: "Dias (F = folga)", render: (pattern) => (
      <span className="block min-w-40 whitespace-normal">{describeCycle(pattern, shifts)}</span>
    ) },
    { key: "regime", header: "12x36", render: (pattern) => (pattern.twelveByThirtySix ? "Sim" : "Não") },
    { key: "actions", header: "Ações", render: (pattern) => (
      <div className="flex gap-2">
        {!pattern.archived && <PatternDialog pattern={pattern} shifts={shifts} />}
        <ArchiveButton itemName={`padrão ${pattern.name}`} archived={pattern.archived}
          onClick={() => onToggleArchive(pattern)} />
      </div>
    ) },
  ];
}

export function PatternList({ patterns, shifts, onToggleArchive }: PatternListProps) {
  return (
    <DataTable caption="Padrões de escala" columns={columns({ shifts, onToggleArchive })} rows={patterns}
      getRowId={(pattern) => pattern.id} />
  );
}
