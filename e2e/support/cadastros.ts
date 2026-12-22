import { expect, type Browser, type Page } from "@playwright/test";
import { fillNewPassword } from "./pages";
import { STRONG_PASSWORD, uniqueCpf } from "./uniqueData";

const NO_SESSION = { cookies: [], origins: [] };

export const ESTABLISHMENT = "Unidade E2E";

export async function createStructure(page: Page, departments: string[]): Promise<void> {
  await page.getByRole("link", { name: "Estrutura" }).click();
  await page.getByRole("button", { name: "Nova unidade" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByLabel("Nome", { exact: true }).fill(ESTABLISHMENT);
  await dialog.getByLabel("UF").fill("PE");
  await dialog.getByLabel("Município").fill("Recife");
  await dialog.getByRole("button", { name: "Salvar" }).click();
  for (const department of departments) {
    await page.getByRole("button", { name: `Novo setor em ${ESTABLISHMENT}` }).click();
    await page.getByRole("dialog").getByLabel("Nome do setor").fill(department);
    await page.getByRole("dialog").getByRole("button", { name: "Salvar" }).click();
    await expect(page.getByRole("list", { name: `Setores de ${ESTABLISHMENT}` })).toContainText(department);
  }
}

export async function registerEmployee(page: Page, employee: { name: string; email: string; department: string }) {
  await page.getByRole("link", { name: "Funcionários" }).click();
  await page.getByRole("link", { name: "Cadastrar funcionário" }).click();
  await expect(page.getByRole("heading", { name: "Cadastrar funcionário" })).toBeVisible();
  await page.getByLabel("Nome", { exact: true }).fill(employee.name);
  await page.getByLabel("CPF", { exact: true }).fill(uniqueCpf());
  await page.getByLabel("E-mail (opcional)").fill(employee.email);
  await page.getByLabel("Cargo").fill("Frentista");
  await page.getByLabel("Data de admissão").fill("2026-12-01");
  await page.getByLabel("Jornada contratual (horas por semana)").fill("44");
  await page.getByLabel("Setor", { exact: true }).selectOption({ label: `${ESTABLISHMENT} · ${employee.department}` });
  await page.getByRole("button", { name: "Salvar" }).click();
  await expect(page.getByRole("heading", { name: employee.name })).toBeVisible();
}

export async function inviteManager(page: Page, manager: { email: string; department: string }): Promise<void> {
  await page.getByRole("link", { name: "Gestores" }).click();
  await page.getByRole("button", { name: "Convidar gestor" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByLabel("Nome", { exact: true }).fill("Gestora E2E");
  await dialog.getByLabel("E-mail").fill(manager.email);
  await dialog.getByLabel(`${ESTABLISHMENT} · ${manager.department}`).check();
  await dialog.getByRole("button", { name: "Enviar convite" }).click();
  await expect(dialog).toBeHidden();
}

export async function acceptAsNewAccount(browser: Browser, baseURL: string, invitationPath: string): Promise<Page> {
  const context = await browser.newContext({ baseURL, locale: "pt-BR", storageState: NO_SESSION });
  const page = await context.newPage();
  await page.goto(invitationPath);
  await fillNewPassword(page, STRONG_PASSWORD);
  await page.getByLabel("Li e aceito os termos de uso e a política de privacidade.").check();
  await page.getByRole("button", { name: "Criar conta e entrar" }).click();
  return page;
}
