import { toast } from "sonner";
import { archivePattern, reactivatePattern } from "@/services/patternService";
import type { SchedulePattern } from "@/types/schedule";
import { usePatternMutation } from "./usePatterns";

export type PatternActions = { toggleArchive: (pattern: SchedulePattern) => void; error: Error | null };

export function usePatternActions(): PatternActions {
  const mutation = usePatternMutation((pattern: SchedulePattern) =>
    pattern.archived ? reactivatePattern(pattern.id) : archivePattern(pattern.id));
  const toggleArchive = (pattern: SchedulePattern) => mutation.mutate(pattern, {
    onSuccess: (saved) => toast.success(`Padrão ${saved.name} ${saved.archived ? "arquivado" : "reativado"}.`),
  });
  return { toggleArchive, error: mutation.error };
}
