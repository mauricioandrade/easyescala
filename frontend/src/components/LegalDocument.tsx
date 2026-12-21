import type { ReactNode } from "react";
import { useSearchParams } from "react-router";

type LegalDocumentProps = {
  title: string;
  children: ReactNode;
};

export function LegalDocument({ title, children }: LegalDocumentProps) {
  const [searchParams] = useSearchParams();
  const version = searchParams.get("versao");
  return (
    <main className="mx-auto grid max-w-2xl gap-4 p-6">
      <p className="text-sm font-semibold tracking-tight text-primary">EasyEscala</p>
      <h1 className="text-2xl font-semibold">{title}</h1>
      <p className="w-fit rounded-md bg-amber-100 px-2 py-1 text-sm text-amber-900">
        Versão piloto{version ? ` ${version}` : ""}: texto provisório, será substituído pela versão definitiva.
      </p>
      <div className="grid gap-3 text-sm leading-relaxed">{children}</div>
    </main>
  );
}
