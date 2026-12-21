import type { Subscription } from "@/types/admin";

export type BannerMessage = { text: string; tone: "info" | "danger" };

const SUSPENDED_TEXT = "Assinatura suspensa, fale com o suporte. Você pode consultar, mas não alterar.";

function trialText(daysLeft: number): string {
  if (daysLeft <= 0) return "Teste grátis: último dia";
  if (daysLeft === 1) return "Teste grátis: 1 dia restante";
  return `Teste grátis: ${daysLeft} dias restantes`;
}

export function bannerMessage(subscription: Subscription): BannerMessage | null {
  if (subscription.status === "SUSPENDED" || subscription.status === "CANCELLED") {
    return { text: SUSPENDED_TEXT, tone: "danger" };
  }
  if (subscription.status === "TRIAL" && subscription.trialDaysLeft !== undefined) {
    return { text: trialText(subscription.trialDaysLeft), tone: "info" };
  }
  return null;
}
