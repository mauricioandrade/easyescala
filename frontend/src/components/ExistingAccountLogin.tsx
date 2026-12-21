import { Link } from "react-router";
import { ROUTES } from "@/utils/sessionRoutes";

type ExistingAccountLoginProps = {
  returnTo: string;
  message?: string;
};

const BUTTON_LINK_CLASS =
  "inline-flex h-9 items-center justify-center rounded-lg bg-primary px-3 text-sm font-medium text-primary-foreground";
const DEFAULT_MESSAGE = "Você já tem uma conta com este e-mail. Entre com ela para aceitar o convite.";

export function ExistingAccountLogin({ returnTo, message = DEFAULT_MESSAGE }: ExistingAccountLoginProps) {
  return (
    <div className="grid gap-3">
      <p className="text-sm">{message}</p>
      <Link to={ROUTES.login} state={{ from: returnTo }} className={BUTTON_LINK_CLASS}>
        Entrar para aceitar
      </Link>
    </div>
  );
}
