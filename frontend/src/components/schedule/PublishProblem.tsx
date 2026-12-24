import type { usePublishSchedule } from "@/hooks/usePublishSchedule";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { FormAlert } from "../FormAlert";
import { EditProblem } from "./EditProblem";

const NEW_WARNINGS = "Apareceram avisos novos. Confira a lista antes de publicar.";

type PublishProblemProps = {
  publication: ReturnType<typeof usePublishSchedule>;
  grid: ScheduleGrid;
  onReload: () => void;
};

export function PublishProblem({ publication, grid, onReload }: PublishProblemProps) {
  if (publication.hasNewWarnings) return <FormAlert message={NEW_WARNINGS} />;
  return <EditProblem error={publication.error} grid={grid} onReload={onReload} />;
}
