import { useState } from "react";
import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { shortDate } from "@/utils/scheduleMonth";
import { FormDialog } from "../structure/FormDialog";
import { HolidayQueueContent } from "./HolidayQueueContent";

const DESCRIPTION = "Quem trabalhou menos feriados no ano vem primeiro. Em empate, quem não trabalhou o último.";

type HolidayQueueDialogProps = { schedule: Versioned<ScheduleGrid>; date: string; name: string };

export function HolidayQueueDialog({ schedule, date, name }: HolidayQueueDialogProps) {
  const [isOpen, setIsOpen] = useState(false);
  return (
    <FormDialog open={isOpen} onOpenChange={setIsOpen}
      trigger={{ label: `Quem trabalha em ${shortDate(date)}`, variant: "outline" }}
      heading={{ title: `Quem trabalha em ${shortDate(date)}, ${name}`, description: DESCRIPTION }}>
      <HolidayQueueContent schedule={schedule} date={date} onDone={() => setIsOpen(false)} />
    </FormDialog>
  );
}
