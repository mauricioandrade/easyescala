import { useState } from "react";
import { EstablishmentDialog } from "@/components/structure/EstablishmentDialog";
import { EstablishmentsPanel } from "@/components/structure/EstablishmentsPanel";
import { Tabs } from "@/components/Tabs";
import type { ArchiveStatus } from "@/types/structure";

const TABS: { id: ArchiveStatus; label: string }[] = [
  { id: "ACTIVE", label: "Ativas" },
  { id: "ARCHIVED", label: "Arquivadas" },
];

export function StructureView() {
  const [status, setStatus] = useState<ArchiveStatus>("ACTIVE");
  return (
    <section className="grid gap-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h1 className="text-2xl font-semibold">Estrutura</h1>
        <EstablishmentDialog />
      </div>
      <Tabs label="Situação das unidades" tabs={TABS} activeId={status}
        onChange={(id) => setStatus(id === "ARCHIVED" ? "ARCHIVED" : "ACTIVE")} />
      <div role="tabpanel" id={`panel-${status}`} aria-labelledby={`tab-${status}`}>
        <EstablishmentsPanel key={status} status={status} />
      </div>
    </section>
  );
}
