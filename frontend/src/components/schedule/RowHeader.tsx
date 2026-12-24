import type { GridRow } from "@/types/scheduleGrid";

export function RowHeader({ row }: { row: GridRow }) {
  return (
    <th scope="row" className="sticky left-0 z-10 max-w-32 border-r border-b bg-background px-2 py-1 text-left
      font-medium sm:max-w-52 sm:px-3">
      <span className="block truncate" title={row.name}>{row.name}</span>
      <span className="block truncate text-xs font-normal text-muted-foreground">
        {row.patternName ?? "Sem padrão"}
      </span>
    </th>
  );
}
