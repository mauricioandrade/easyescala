import { useLocation, useParams } from "react-router";
import { InvitationAcceptance } from "@/components/InvitationAcceptance";
import { InvitationUnavailable } from "@/components/InvitationUnavailable";
import { PageLoading } from "@/components/PageLoading";
import { useInvitation } from "@/hooks/useInvitation";
import { invitationOutcome } from "@/utils/invitationOutcome";

export function AcceptInvitationView() {
  const { token = "" } = useParams();
  const location = useLocation();
  const invitation = useInvitation(token);
  if (invitation.isPending) return <PageLoading />;
  if (invitation.isError) {
    const outcome = invitationOutcome(invitation.error);
    const reason = outcome === "invalid" || outcome === "expired" ? outcome : "failed";
    return <InvitationUnavailable reason={reason} error={invitation.error} onRetry={() => void invitation.refetch()} />;
  }
  return <InvitationAcceptance token={token} preview={invitation.data} returnTo={location.pathname} />;
}
