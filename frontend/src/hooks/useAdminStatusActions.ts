import { toast } from "sonner";
import type { Member } from "@/types/admin";
import { useConfirmAction, type ConfirmAction } from "./useConfirmAction";
import { useUpdateMemberStatus } from "./useMembers";

const STATUS_WORDS: Record<Member["status"], string> = { ACTIVE: "ativo", INACTIVE: "inativo" };

type AdminStatusActions = {
  confirm: ConfirmAction<Member>;
  confirmChange: () => void;
  isPending: boolean;
  error: Error | null;
};

export function useAdminStatusActions(): AdminStatusActions {
  const confirm = useConfirmAction<Member>();
  const update = useUpdateMemberStatus();
  const confirmChange = () => {
    const target = confirm.target;
    if (!target) return;
    const status = target.status === "ACTIVE" ? "INACTIVE" : "ACTIVE";
    update.mutate({ id: target.id, status }, {
      onSuccess: (member) => toast.success(`${member.name} agora está ${STATUS_WORDS[member.status]}.`),
      onSettled: confirm.close,
    });
  };
  return { confirm, confirmChange, isPending: update.isPending, error: update.error };
}
