import { useState } from "react";
import { AdminsPanel } from "@/components/admin/AdminsPanel";
import { InvitationsPanel } from "@/components/admin/InvitationsPanel";
import { Tabs } from "@/components/Tabs";

const TABS = [
  { id: "admins", label: "Admins" },
  { id: "invitations", label: "Convites" },
];

export function AdminMembersView() {
  const [activeTab, setActiveTab] = useState(TABS[0].id);
  return (
    <section className="grid gap-4">
      <h1 className="text-2xl font-semibold">Administradores</h1>
      <Tabs label="Administradores e convites" tabs={TABS} activeId={activeTab} onChange={setActiveTab} />
      <div role="tabpanel" id={`panel-${activeTab}`} aria-labelledby={`tab-${activeTab}`}>
        {activeTab === "admins" ? <AdminsPanel /> : <InvitationsPanel />}
      </div>
    </section>
  );
}
