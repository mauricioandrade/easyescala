import type { ArchiveStatus, StructureItem } from "@/types/structure";

export const EMPTY_MESSAGES: Record<ArchiveStatus, string> = {
  ACTIVE: "Nenhuma unidade ativa. Crie a primeira unidade para cadastrar setores.",
  ARCHIVED: "Nenhuma unidade arquivada.",
};

export function archiveConfirmContent(item: StructureItem | null) {
  const isEstablishment = item?.kind === "establishment";
  return {
    title: `Arquivar ${item?.name ?? ""}?`,
    description: isEstablishment
      ? "A unidade e os setores dela deixam de aparecer nas escolhas. O histórico continua guardado."
      : "O setor deixa de aparecer nas escolhas. O histórico continua guardado.",
    confirmLabel: "Arquivar",
  };
}
