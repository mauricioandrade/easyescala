import { LegalDocument } from "@/components/LegalDocument";

export function PrivacyView() {
  return (
    <LegalDocument title="Política de privacidade">
      <p>Tratamos os dados pessoais seguindo a Lei Geral de Proteção de Dados (LGPD).</p>
      <p>Usamos nome, e-mail e dados de trabalho só para montar e mostrar as escalas da empresa em que você tem
        acesso.</p>
      <p>Cada empresa só vê os próprios dados. Senhas são guardadas de forma protegida e nunca aparecem para
        ninguém.</p>
      <p>Atestados são dados de saúde: ficam guardados com criptografia e só são vistos por quem precisa.</p>
      <p>Você pode pedir acesso, correção ou exclusão dos seus dados ao administrador da sua empresa.</p>
    </LegalDocument>
  );
}
