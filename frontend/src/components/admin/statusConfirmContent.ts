import type { Invitation, Member } from "@/types/admin";

type ConfirmContent = { title: string; description: string; confirmLabel: string };

export function statusConfirmContent(member: Member | null): ConfirmContent {
  if (member?.status === "INACTIVE") {
    return {
      title: `Reativar ${member.name}?`,
      description: "A pessoa volta a ter acesso à empresa com a mesma conta.",
      confirmLabel: "Reativar",
    };
  }
  return {
    title: `Desativar ${member?.name ?? "administrador"}?`,
    description:
      "A pessoa perde o acesso agora: as sessões abertas são encerradas e os convites que ela enviou são cancelados.",
    confirmLabel: "Desativar",
  };
}

export function revokeConfirmContent(invitation: Invitation | null): ConfirmContent {
  return {
    title: "Cancelar convite?",
    description: `O link enviado para ${invitation?.email ?? "a pessoa"} deixa de funcionar.`,
    confirmLabel: "Cancelar convite",
  };
}
