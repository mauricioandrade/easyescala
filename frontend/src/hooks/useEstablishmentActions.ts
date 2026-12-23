import { toast } from "sonner";
import { archiveDepartment, reactivateDepartment } from "@/services/departmentService";
import { archiveEstablishment, reactivateEstablishment } from "@/services/establishmentService";
import type { StructureItem } from "@/types/structure";
import { useConfirmAction, type ConfirmAction } from "./useConfirmAction";
import { useStructureMutation } from "./useEstablishments";

type StructureActions = {
  archiveConfirm: ConfirmAction<StructureItem>;
  confirmArchive: () => void;
  reactivate: (item: StructureItem) => void;
  isPending: boolean;
  error: Error | null;
};

function archive(item: StructureItem): Promise<unknown> {
  return item.kind === "establishment" ? archiveEstablishment(item.id) : archiveDepartment(item.id);
}

function reactivateItem(item: StructureItem): Promise<unknown> {
  return item.kind === "establishment" ? reactivateEstablishment(item.id) : reactivateDepartment(item.id);
}

export function useEstablishmentActions(): StructureActions {
  const archiveConfirm = useConfirmAction<StructureItem>();
  const archiveMutation = useStructureMutation(archive);
  const reactivateMutation = useStructureMutation(reactivateItem);
  const confirmArchive = () => {
    const target = archiveConfirm.target;
    if (!target) return;
    reactivateMutation.reset();
    archiveMutation.mutate(target, {
      onSuccess: () => toast.success(`${target.name} foi arquivado.`),
      onSettled: archiveConfirm.close,
    });
  };
  const reactivate = (item: StructureItem) => {
    archiveMutation.reset();
    reactivateMutation.mutate(item, { onSuccess: () => toast.success(`${item.name} foi reativado.`) });
  };
  return {
    archiveConfirm,
    confirmArchive,
    reactivate,
    isPending: archiveMutation.isPending || reactivateMutation.isPending,
    error: archiveMutation.error ?? reactivateMutation.error,
  };
}
