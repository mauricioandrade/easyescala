import type { Invitation } from "@/types/admin";
import { formatDateTime } from "@/utils/formatDate";
import type { Column } from "../DataTable";
import { StatusBadge } from "../StatusBadge";
import { InvitationActions, type InvitationHandlers } from "./InvitationActions";

export function invitationColumns(handlers: InvitationHandlers): Column<Invitation>[] {
  return [
    { key: "name", header: "Nome", render: (invitation) => invitation.name },
    { key: "email", header: "E-mail", render: (invitation) => invitation.email },
    { key: "status", header: "Situação", render: (invitation) => <StatusBadge status={invitation.status} /> },
    { key: "expiresAt", header: "Vence em", render: (invitation) => formatDateTime(invitation.expiresAt) },
    {
      key: "actions",
      header: "Ações",
      render: (invitation) => <InvitationActions invitation={invitation} handlers={handlers} />,
    },
  ];
}
