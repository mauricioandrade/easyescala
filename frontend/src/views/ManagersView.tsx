import { useState } from "react";
import { ManagerInvitationsPanel } from "@/components/manager/ManagerInvitationsPanel";
import { ManagerInviteDialog } from "@/components/manager/ManagerInviteDialog";
import { ManagersPanel } from "@/components/manager/ManagersPanel";
import { Tabs } from "@/components/Tabs";

const TABS = [
  { id: "managers", label: "Gestores" },
  { id: "manager-invitations", label: "Convites" },
];

export function ManagersView() {
  const [activeTab, setActiveTab] = useState(TABS[0].id);
  return (
    <section className="grid gap-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h1 className="text-2xl font-semibold">Gestores</h1>
        <ManagerInviteDialog />
      </div>
      <Tabs label="Gestores e convites" tabs={TABS} activeId={activeTab} onChange={setActiveTab} />
      <div role="tabpanel" id={`panel-${activeTab}`} aria-labelledby={`tab-${activeTab}`}>
        {activeTab === "managers" ? <ManagersPanel /> : <ManagerInvitationsPanel />}
      </div>
    </section>
  );
}
