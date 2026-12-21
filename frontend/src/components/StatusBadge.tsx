import { cn } from "@/lib/utils";
import { statusInfo, type StatusTone } from "@/utils/statusLabels";

const TONE_CLASSES: Record<StatusTone, string> = {
  positive: "bg-emerald-100 text-emerald-900",
  neutral: "bg-muted text-muted-foreground",
  warning: "bg-amber-100 text-amber-900",
  negative: "bg-red-100 text-red-900",
};

type StatusBadgeProps = {
  status: string;
};

export function StatusBadge({ status }: StatusBadgeProps) {
  const info = statusInfo(status);
  return (
    <span className={cn("inline-flex rounded-full px-2 py-0.5 text-xs font-medium", TONE_CLASSES[info.tone])}>
      {info.label}
    </span>
  );
}
