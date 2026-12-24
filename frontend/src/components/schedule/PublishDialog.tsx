import { useState } from "react";
import { Button } from "@/components/ui/button";
import { usePublishSchedule } from "@/hooks/usePublishSchedule";
import { useReloadSchedule } from "@/hooks/useScheduleEdit";
import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { monthLabel } from "@/utils/scheduleMonth";
import { FormDialog } from "../structure/FormDialog";
import { PublishProblem } from "./PublishProblem";
import { PublishWarnings } from "./PublishWarnings";

const TRIGGER = { label: "Publicar", variant: "default" as const };

export function PublishDialog({ schedule }: { schedule: Versioned<ScheduleGrid> }) {
  const [isOpen, setIsOpen] = useState(false);
  const publication = usePublishSchedule(schedule);
  const reload = useReloadSchedule(schedule);
  const changeOpen = (open: boolean) => {
    publication.reset();
    setIsOpen(open);
  };
  const heading = { title: `Publicar a escala de ${monthLabel(schedule.data.month)}`,
    description: "Depois de publicada, a escala não pode mais ser alterada por aqui." };
  const label = publication.warnings.length > 0 ? "Publicar mesmo assim" : "Publicar escala";
  return (
    <FormDialog open={isOpen} onOpenChange={changeOpen} trigger={TRIGGER} heading={heading}>
      <div className="grid max-h-[55svh] gap-3 overflow-y-auto overscroll-contain">
        <PublishProblem publication={publication} grid={schedule.data}
          onReload={() => { reload(); publication.reset(); }} />
        <PublishWarnings warnings={publication.warnings} grid={schedule.data} />
      </div>
      <Button disabled={publication.isPending} onClick={publication.publish}>
        {publication.isPending ? "Publicando…" : label}
      </Button>
    </FormDialog>
  );
}
