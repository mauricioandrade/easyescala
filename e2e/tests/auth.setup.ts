import { expect, test as setup } from "@playwright/test";
import { PLATFORM_ADMIN_STATE, platformAdmin } from "../support/env";
import { logIn } from "../support/pages";

setup("log in as the platform admin", async ({ page }) => {
  await logIn(page, platformAdmin());

  await expect(page.getByRole("heading", { name: "Empresas" })).toBeVisible();
  await page.context().storageState({ path: PLATFORM_ADMIN_STATE });
});
