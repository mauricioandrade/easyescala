import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { formatDateTime } from "@/utils/formatDate";
import { PublishDialog } from "./PublishDialog";
import { PublishedBadge } from "./PublishedBadge";

export function ScheduleStatusLine({ schedule }: { schedule: Versioned<ScheduleGrid> }) {
  const { status, publishedAt, publishedBy } = schedule.data;
  const author = publishedBy ? ` por ${publishedBy.name}` : "";
  const isPublished = status === "PUBLISHED";
  return (
    <div className="flex flex-wrap items-center gap-3 text-sm">
      <PublishedBadge isPublished={isPublished} />
      {isPublished && (
        <p className="text-muted-foreground">
          Publicada em {formatDateTime(publishedAt ?? undefined)}{author}. Não pode mais ser alterada.
        </p>
      )}
      {status === "DRAFT" && <PublishDialog schedule={schedule} />}
    </div>
  );
}
