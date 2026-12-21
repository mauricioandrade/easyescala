import { AuthCard } from "./AuthCard";
import { FormAlert } from "./FormAlert";
import { ProblemAlert } from "./ProblemAlert";

type InvitationUnavailableProps = {
  reason: "invalid" | "expired" | "failed";
  error?: unknown;
  onRetry?: () => void;
};

const MESSAGES = {
  invalid: { title: "Convite inválido", text: "Este convite não é válido ou já foi usado." },
  expired: { title: "Convite expirado", text: "Este convite expirou." },
} as const;

const ASK_ADMIN = "Peça um novo convite ao administrador da empresa.";

export function InvitationUnavailable({ reason, error, onRetry }: InvitationUnavailableProps) {
  if (reason === "failed") {
    return <AuthCard title="Convite"><ProblemAlert error={error} onRetry={onRetry} /></AuthCard>;
  }
  return (
    <AuthCard title={MESSAGES[reason].title}>
      <FormAlert message={`${MESSAGES[reason].text} ${ASK_ADMIN}`} />
    </AuthCard>
  );
}
