import { useAuthenticatedSession } from "@/hooks/useSession";
import { activeMembership } from "@/utils/sessionRoutes";

export function HomeView() {
  const session = useAuthenticatedSession();
  const companyName = activeMembership(session)?.companyName;
  const firstName = session.user.name.split(" ")[0];
  return (
    <section className="grid gap-2">
      <h1 className="text-2xl font-semibold">Olá, {firstName}</h1>
      <p className="text-muted-foreground">
        {session.user.platformAdmin
          ? "Área da plataforma: o cadastro e a lista de empresas chegam na próxima etapa."
          : `Você está em ${companyName ?? "sua empresa"}. As escalas chegam nas próximas etapas.`}
      </p>
    </section>
  );
}
