import { expect, test } from "@playwright/test";
import { createCompanyAdmin } from "../support/api";
import { acceptAsNewAccount, createStructure, inviteManager, registerEmployee } from "../support/cadastros";
import { linkFromLatestEmail } from "../support/mailpit";
import { logIn } from "../support/pages";
import { STRONG_PASSWORD, uniqueEmail } from "../support/uniqueData";

test.use({ storageState: { cookies: [], origins: [] } });

test("should set up structure and people from the admin down to the employee seeing own data", async ({
  page, browser, baseURL, request,
}) => {
  const origin = baseURL ?? "";
  const adminEmail = await createCompanyAdmin(origin, request);
  const managerEmail = uniqueEmail("manager");
  const employeeEmail = uniqueEmail("employee");

  await logIn(page, { email: adminEmail, password: STRONG_PASSWORD });
  await createStructure(page, ["Pista", "Caixa"]);
  await registerEmployee(page, { name: "Ana Pista", email: employeeEmail, department: "Pista" });
  await expect(page.getByText("1 de 10 funcionários")).toBeVisible();
  await registerEmployee(page, { name: "Bruno Caixa", email: uniqueEmail("other"), department: "Caixa" });
  await inviteManager(page, { email: managerEmail, department: "Pista" });

  const manager = await acceptAsNewAccount(browser, origin,
    await linkFromLatestEmail(request, managerEmail, "/convite/"));
  await expect(manager.getByRole("heading", { name: "Funcionários" })).toBeVisible();
  await expect(manager.getByRole("link", { name: "Ana Pista" })).toBeVisible();
  await expect(manager.getByText("Bruno Caixa")).toBeHidden();

  await manager.getByRole("link", { name: "Ana Pista" }).click();
  await manager.getByRole("button", { name: "Convidar para o app" }).click();
  await expect(manager.getByText("Convidado.")).toBeVisible();

  const employee = await acceptAsNewAccount(browser, origin,
    await linkFromLatestEmail(request, employeeEmail, "/convite/"));
  await expect(employee.getByRole("heading", { name: "Meus dados" })).toBeVisible();
  await expect(employee.getByText("Ana Pista", { exact: true })).toBeVisible();
  await expect(employee.getByText(/Sua escala ainda não foi publicada/)).toBeVisible();

  await employee.getByRole("button", { name: "Sair" }).click();
  await expect(employee).toHaveURL(/\/entrar$/);
});
