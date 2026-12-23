import { useState } from "react";
import { SettingsPanel } from "@/components/schedule-setup/SettingsPanel";
import { ShiftsPanel } from "@/components/schedule-setup/ShiftsPanel";
import { Tabs } from "@/components/Tabs";

const TABS = [
  { id: "shifts", label: "Turnos" },
  { id: "settings", label: "Geral" },
];

export function ScheduleSetupView() {
  const [tab, setTab] = useState("shifts");
  return (
    <section className="grid gap-4">
      <h1 className="text-2xl font-semibold">Configurar escala</h1>
      <Tabs label="Partes da configuração" tabs={TABS} activeId={tab} onChange={setTab} />
      <div role="tabpanel" id={`panel-${tab}`} aria-labelledby={`tab-${tab}`}>
        {tab === "shifts" ? <ShiftsPanel /> : <SettingsPanel />}
      </div>
    </section>
  );
}
