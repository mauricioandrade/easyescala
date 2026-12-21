import { PageLoading } from "@/components/PageLoading";
import { useSession } from "@/hooks/useSession";
import type { InvitationPreview } from "@/types/invitation";
import { AcceptInvitationForm } from "./AcceptInvitationForm";
import { AuthCard } from "./AuthCard";
import { ExistingAccountLogin } from "./ExistingAccountLogin";

type InvitationAcceptanceProps = {
  token: string;
  preview: InvitationPreview;
  returnTo: string;
};

export function InvitationAcceptance({ token, preview, returnTo }: InvitationAcceptanceProps) {
  const { session, isLoading } = useSession();
  if (preview.existingAccount && isLoading) return <PageLoading />;
  const mustLogIn = preview.existingAccount && !session;
  return (
    <AuthCard title={`Convite para ${preview.companyName}`}
      description={`Olá, ${preview.inviteeName}. Confira se este convite é para você antes de continuar.`}>
      {mustLogIn
        ? <ExistingAccountLogin returnTo={returnTo} />
        : <AcceptInvitationForm token={token} preview={preview} returnTo={returnTo} />}
    </AuthCard>
  );
}
