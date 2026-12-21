import { Link } from "react-router";

export function NotFoundView() {
  return (
    <main className="flex min-h-svh flex-col items-center justify-center gap-4 p-6 text-center">
      <h1 className="text-2xl font-semibold">Página não encontrada</h1>
      <p className="text-muted-foreground">O endereço que você abriu não existe ou foi movido.</p>
      <Link to="/" className="font-medium text-primary underline underline-offset-4">
        Voltar para o início
      </Link>
    </main>
  );
}
