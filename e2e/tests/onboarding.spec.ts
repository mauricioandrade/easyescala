import { expect, test, type Page } from "@playwright/test";
import { linkFromLatestEmail } from "../support/mailpit";
import { fillNewPassword } from "../support/pages";
import { STRONG_PASSWORD, uniqueCnpj, uniqueEmail } from "../support/uniqueData";

const NO_SESSION = { cookies: [], origins: [] };

async function registerCompany(page: Page, adminEmail: string): Promise<void> {
  await page.goto("/plataforma");
  await page.getByRole("link", { name: "Cadastrar empresa" }).click();
  await expect(page.getByRole("heading", { name: "Cadastrar empresa" })).toBeVisible();
  await page.getByLabel("CNPJ").fill(uniqueCnpj());
  await page.getByLabel("Razão social").fill("Posto Onboarding Ltda");
  await page.getByLabel("Nome fantasia (opcional)").fill("Posto Onboarding");
  await page.getByLabel("UF").fill("PE");
  await page.getByLabel("Município").fill("Recife");
  await page.getByLabel("Plano").fill("Básico");
  await page.getByLabel("Limite de funcionários ativos").fill("25");
  await page.getByLabel("Nome do admin").fill("Rita Onboarding");
  await page.getByLabel("E-mail do admin").fill(adminEmail);
  await page.getByRole("button", { name: "Cadastrar empresa" }).click();
}

async function inviteAnotherAdmin(page: Page, email: string): Promise<void> {
  await page.getByRole("link", { name: "Administradores" }).click();
  await expect(page.getByRole("heading", { name: "Administradores" })).toBeVisible();
  await page.getByRole("tab", { name: "Convites" }).click();
  await page.getByRole("button", { name: "Convidar admin" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByLabel("Nome").fill("Segundo Admin");
  await dialog.getByLabel("E-mail").fill(email);
  await dialog.getByRole("button", { name: "Enviar convite" }).click();
}

test("should onboard a company from registration to its admin inviting another admin", async ({
  page, browser, baseURL, request,
}) => {
  const adminEmail = uniqueEmail("onboarding");
  const secondEmail = uniqueEmail("second");

  await registerCompany(page, adminEmail);
  await expect(page.getByRole("heading", { name: "Posto Onboarding" })).toBeVisible();

  const invitationPath = await linkFromLatestEmail(request, adminEmail, "/convite/");
  const adminContext = await browser.newContext({ baseURL, locale: "pt-BR", storageState: NO_SESSION });
  const admin = await adminContext.newPage();
  await admin.goto(invitationPath);
  await fillNewPassword(admin, STRONG_PASSWORD);
  await admin.getByLabel("Li e aceito os termos de uso e a política de privacidade.").check();
  await admin.getByRole("button", { name: "Criar conta e entrar" }).click();
  await expect(admin.getByRole("status").filter({ hasText: "Teste grátis" })).toBeVisible();

  await inviteAnotherAdmin(admin, secondEmail);
  await expect(admin.getByRole("cell", { name: secondEmail })).toBeVisible();
  expect(await linkFromLatestEmail(request, secondEmail, "/convite/")).toMatch(/^\/convite\//);

  await admin.getByRole("button", { name: "Sair" }).click();
  await expect(admin).toHaveURL(/\/entrar$/);
});
