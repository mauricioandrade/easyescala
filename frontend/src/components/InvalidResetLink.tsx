import { Link } from "react-router";
import { AuthCard } from "./AuthCard";
import { FormAlert } from "./FormAlert";
import { ROUTES } from "@/utils/sessionRoutes";

export function InvalidResetLink() {
  return (
    <AuthCard title="Link inválido">
      <FormAlert message="Este link de redefinição é inválido, já foi usado ou expirou." />
      <Link to={ROUTES.forgotPassword} className="text-sm text-primary underline-offset-4 hover:underline">
        Pedir um novo link
      </Link>
    </AuthCard>
  );
}
