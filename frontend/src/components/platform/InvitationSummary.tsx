import type { AdminInvitationInfo } from "@/types/platform";
import { formatDateTime } from "@/utils/formatDate";
import { StatusBadge } from "../StatusBadge";

export function InvitationSummary({ invitation }: { invitation?: AdminInvitationInfo }) {
  if (!invitation) return <p className="text-sm text-muted-foreground">Nenhum convite encontrado.</p>;
  return (
    <p className="flex flex-wrap items-center gap-2 text-sm">
      {invitation.name} ({invitation.email}) <StatusBadge status={invitation.status} />
      {invitation.expiresAt && (
        <span className="text-muted-foreground">vence em {formatDateTime(invitation.expiresAt)}</span>
      )}
    </p>
  );
}
