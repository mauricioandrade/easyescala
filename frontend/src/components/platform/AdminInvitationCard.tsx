import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { useResendAdminInvitation } from "@/hooks/usePlatformCompany";
import type { AdminInvitationInfo } from "@/types/platform";
import { ProblemAlert } from "../ProblemAlert";
import { InvitationSummary } from "./InvitationSummary";

type AdminInvitationCardProps = { companyId: string; invitation?: AdminInvitationInfo };

export function AdminInvitationCard({ companyId, invitation }: AdminInvitationCardProps) {
  const resend = useResendAdminInvitation(companyId);
  const onResend = () => resend.mutate(undefined, {
    onSuccess: (sent) => toast.success(`Convite reenviado para ${sent.email}.`),
  });
  return (
    <section aria-labelledby="invitation-title" className="grid gap-2 rounded-xl border p-4">
      <h2 id="invitation-title" className="text-lg font-semibold">Primeiro administrador</h2>
      {resend.error && <ProblemAlert error={resend.error} />}
      <InvitationSummary invitation={invitation} />
      {invitation?.status !== "ACCEPTED" && (
        <Button variant="outline" className="w-fit" disabled={resend.isPending} onClick={onResend}>
          Reenviar convite
        </Button>
      )}
    </section>
  );
}
