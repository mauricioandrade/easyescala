import { LegalDocument } from "@/components/LegalDocument";

export function TermsView() {
  return (
    <LegalDocument title="Termos de uso">
      <p>O EasyEscala é um sistema para montar, conferir e publicar escalas de trabalho. Ele não registra ponto
        nem calcula valores de salário.</p>
      <p>Os avisos sobre a lei trabalhista ajudam a conferir a escala, mas não são aconselhamento jurídico. A
        empresa continua responsável pelas escalas que publica.</p>
      <p>Cada pessoa usa a própria conta e guarda a própria senha. A empresa responde pelo uso das contas que
        convidar.</p>
      <p>Durante o período de teste e o piloto, funções podem mudar. Avisaremos as mudanças importantes.</p>
      <p>Regras de cancelamento e de exclusão de dados serão detalhadas na versão definitiva destes termos.</p>
    </LegalDocument>
  );
}
