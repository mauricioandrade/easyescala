import { expect, test } from "@playwright/test";
import { createCompanyAdmin } from "../support/api";
import { linkFromLatestEmail } from "../support/mailpit";
import { fillNewPassword, logIn } from "../support/pages";

const NEW_PASSWORD = "Nova-senha-segura-2026";

test.use({ storageState: { cookies: [], origins: [] } });

test("should let a user who forgot the password set a new one and log in with it", async ({
  page, baseURL, request,
}) => {
  const email = await createCompanyAdmin(baseURL ?? "", request);

  await page.goto("/entrar");
  await page.getByRole("link", { name: /Esqueci/ }).click();
  await expect(page.getByRole("heading", { name: "Esqueci minha senha" })).toBeVisible();
  await page.getByLabel("E-mail").fill(email);
  await page.getByRole("button", { name: "Enviar link" }).click();
  await expect(page.getByText(/enviamos um link para redefinir a senha/)).toBeVisible();

  await page.goto(await linkFromLatestEmail(request, email, "/redefinir-senha/"));
  await fillNewPassword(page, NEW_PASSWORD);
  await page.getByRole("button", { name: "Salvar nova senha" }).click();
  await expect(page.getByText("Senha redefinida. Entre com a nova senha.")).toBeVisible();

  await logIn(page, { email, password: NEW_PASSWORD });
  await expect(page.getByRole("button", { name: "Sair" })).toBeVisible();
});
