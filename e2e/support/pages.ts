import type { Page } from "@playwright/test";

export async function logIn(page: Page, credentials: { email: string; password: string }): Promise<void> {
  await page.goto("/entrar");
  await page.getByLabel("E-mail").fill(credentials.email);
  await page.getByLabel("Senha", { exact: true }).fill(credentials.password);
  await page.getByRole("button", { name: "Entrar" }).click();
}

export async function fillNewPassword(page: Page, password: string): Promise<void> {
  await page.getByLabel("Nova senha", { exact: true }).fill(password);
  await page.getByLabel("Confirme a nova senha", { exact: true }).fill(password);
}
