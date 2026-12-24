import { useScheduleSettings } from "@/hooks/useScheduleSettings";
import { QueryState } from "../QueryState";
import { ScheduleSettingsForm } from "./ScheduleSettingsForm";

export function SettingsPanel() {
  const settings = useScheduleSettings();
  return (
    <QueryState isPending={settings.isPending} error={settings.error} isEmpty={false} emptyMessage={null}
      onRetry={() => void settings.refetch()}>
      {settings.data && <ScheduleSettingsForm key={settings.data.etag} settings={settings.data} />}
    </QueryState>
  );
}
