import { useState } from "react";
import { CoveragePanel } from "@/components/schedule-setup/CoveragePanel";
import { HolidaysPanel } from "@/components/schedule-setup/HolidaysPanel";
import { PatternsPanel } from "@/components/schedule-setup/PatternsPanel";
import { SettingsPanel } from "@/components/schedule-setup/SettingsPanel";
import { ShiftsPanel } from "@/components/schedule-setup/ShiftsPanel";
import { Tabs } from "@/components/Tabs";

const TABS = [
  { id: "shifts", label: "Turnos", panel: <ShiftsPanel /> },
  { id: "patterns", label: "Padrões", panel: <PatternsPanel /> },
  { id: "holidays", label: "Feriados", panel: <HolidaysPanel /> },
  { id: "coverage", label: "Cobertura", panel: <CoveragePanel /> },
  { id: "settings", label: "Geral", panel: <SettingsPanel /> },
];

export function ScheduleSetupView() {
  const [activeId, setActiveId] = useState("shifts");
  return (
    <section className="grid gap-4">
      <h1 className="text-2xl font-semibold">Configurar escala</h1>
      <Tabs label="Partes da configuração" tabs={TABS} activeId={activeId} onChange={setActiveId} />
      <div role="tabpanel" id={`panel-${activeId}`} aria-labelledby={`tab-${activeId}`}>
        {TABS.find((tab) => tab.id === activeId)?.panel}
      </div>
    </section>
  );
}
