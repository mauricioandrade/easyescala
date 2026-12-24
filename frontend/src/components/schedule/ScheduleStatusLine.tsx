import type { ScheduleGrid } from "@/types/scheduleGrid";
import { formatDateTime } from "@/utils/formatDate";
import { PublishedBadge } from "./PublishedBadge";

export function ScheduleStatusLine({ grid }: { grid: ScheduleGrid }) {
  const isPublished = grid.status === "PUBLISHED";
  return (
    <div className="flex flex-wrap items-center gap-3 text-sm">
      <PublishedBadge isPublished={isPublished} />
      {isPublished && (
        <p className="text-muted-foreground">
          Publicada em {formatDateTime(grid.publishedAt ?? undefined)}. Não pode mais ser alterada.
        </p>
      )}
    </div>
  );
}
