import { cn } from "@/lib/utils";

export type TabItem = { id: string; label: string };

type TabsProps = {
  label: string;
  tabs: TabItem[];
  activeId: string;
  onChange: (id: string) => void;
};

export function Tabs({ label, tabs, activeId, onChange }: TabsProps) {
  return (
    <div role="tablist" aria-label={label} className="flex flex-wrap gap-1 border-b">
      {tabs.map((tab) => (
        <button key={tab.id} type="button" role="tab" id={`tab-${tab.id}`} aria-controls={`panel-${tab.id}`}
          aria-selected={tab.id === activeId} onClick={() => onChange(tab.id)}
          className={cn("-mb-px border-b-2 px-3 py-2 text-sm",
            tab.id === activeId ? "border-primary font-medium" : "border-transparent text-muted-foreground")}>
          {tab.label}
        </button>
      ))}
    </div>
  );
}
