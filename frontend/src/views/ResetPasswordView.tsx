import { useParams } from "react-router";
import { AuthCard } from "@/components/AuthCard";
import { InvalidResetLink } from "@/components/InvalidResetLink";
import { PageLoading } from "@/components/PageLoading";
import { ProblemAlert } from "@/components/ProblemAlert";
import { ResetPasswordForm } from "@/components/ResetPasswordForm";
import { useResetToken } from "@/hooks/usePasswordReset";
import { isNotFound } from "@/utils/apiErrors";

export function ResetPasswordView() {
  const { token = "" } = useParams();
  const tokenCheck = useResetToken(token);
  if (tokenCheck.isPending) return <PageLoading />;
  if (isNotFound(tokenCheck.error)) return <InvalidResetLink />;
  if (tokenCheck.isError) {
    return (
      <AuthCard title="Criar nova senha">
        <ProblemAlert error={tokenCheck.error} onRetry={() => void tokenCheck.refetch()} />
      </AuthCard>
    );
  }
  return <ResetPasswordForm token={token} />;
}
