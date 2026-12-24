import { expect, test, type Page } from "@playwright/test";
import { createCompanyAdmin } from "../support/api";
import { acceptAsNewAccount, createStructure, inviteManager, registerEmployee } from "../support/cadastros";
import { assignPattern, configureSchedule, openSchedule, requireTwoPeoplePerShift } from "../support/escala";
import { linkFromLatestEmail } from "../support/mailpit";
import { logIn } from "../support/pages";
import { nextFebruary } from "../support/scheduleDates";
import { STRONG_PASSWORD, uniqueEmail } from "../support/uniqueData";

const DATES = nextFebruary();
const SHORT_REST = "Pouco descanso entre um turno e outro";
const STAFF = [
  { name: "Ana Pista", anchor: DATES.firstTeam, dayOff: 4 },
  { name: "Bruno Pista", anchor: DATES.firstTeam, dayOff: 6 },
  { name: "Carla Pista", anchor: DATES.secondTeam, dayOff: 4 },
  { name: "Davi Pista", anchor: DATES.secondTeam, dayOff: 6 },
];

test.use({ storageState: { cookies: [], origins: [] } });

test("should take the monthly schedule from the setup to the publication", async ({
  page, browser, baseURL, request,
}) => {
  test.slow();
  const origin = baseURL ?? "";
  const managerEmail = uniqueEmail("manager");
  await logIn(page, { email: await createCompanyAdmin(origin, request), password: STRONG_PASSWORD });
  await createStructure(page, ["Pista", "Caixa"]);
  await configureSchedule(page, { date: DATES.holiday, name: "Aniversário da cidade" });
  await requireTwoPeoplePerShift(page, "Pista");
  for (const employee of STAFF) {
    await registerEmployee(page, { name: employee.name, email: uniqueEmail("staff"), department: "Pista" });
    await assignPattern(page, employee);
  }
  await inviteManager(page, { email: managerEmail, department: "Caixa" });

  await openSchedule(page, "Pista", DATES.month);
  await page.getByRole("button", { name: "Gerar rascunho" }).click();
  await expect(page.getByRole("grid")).toBeVisible();
  await goToShortRest(page);
  await acceptShortRest(page);
  await applyHolidayQueue(page);
  await publish(page);

  const manager = await acceptAsNewAccount(browser, origin,
    await linkFromLatestEmail(request, managerEmail, "/convite/"));
  await expect(manager.getByRole("heading", { name: "Funcionários" })).toBeVisible();
  await manager.goto(page.url());
  await expect(manager.getByText("Não foi possível carregar")).toBeVisible();
  await expect(manager.getByRole("grid")).toBeHidden();
});

async function goToShortRest(page: Page): Promise<void> {
  await page.getByRole("button", { name: "Ana Pista: 9 h (sáb 21:00 → dom 06:00)" }).first().click();
  const saturday = page.getByRole("row", { name: /^Ana Pista/ }).getByRole("gridcell", { name: /^sábado, .*Tarde/ });
  await expect(saturday.and(page.locator(":focus"))).toBeInViewport();
}

async function acceptShortRest(page: Page): Promise<void> {
  const problems = page.getByRole("region", { name: "Problemas da escala" });
  await expect(problems.getByText(/^Ana Pista: 9 h \(sáb 21:00 → dom 06:00\)$/).first()).toBeVisible();
  await problems.getByRole("button", { name: `Marcar como conhecido: ${SHORT_REST}` }).click();
  await page.getByRole("dialog").getByLabel("Motivo").fill("acordo entre os frentistas");
  await page.getByRole("dialog").getByRole("button", { name: "Marcar", exact: true }).click();
  await expect(problems.getByRole("button", { name: `Marcar como conhecido: ${SHORT_REST}` })).toBeHidden();
  await expect(problems.getByText(/^Avisos conhecidos \([1-9]/)).toBeVisible();
}

async function applyHolidayQueue(page: Page): Promise<void> {
  await page.getByRole("button", { name: `Quem trabalha em ${String(DATES.holidayDay).padStart(2, "0")}/02` }).click();
  const dialog = page.getByRole("dialog");
  await expect(dialog.getByRole("list", { name: "Ordem da fila" }).getByRole("listitem")).toHaveCount(4);
  await dialog.getByRole("button", { name: "Aplicar sugestão" }).click();
  await expect(dialog).toBeHidden();
  const holiday = page.getByRole("row", { name: /^Ana Pista/ })
    .getByRole("gridcell", { name: `, ${DATES.holidayDay} de fevereiro` });
  await expect(holiday).toHaveText("M");
}

async function publish(page: Page): Promise<void> {
  await page.getByRole("button", { name: "Publicar", exact: true }).click();
  const dialog = page.getByRole("dialog");
  await expect(dialog.getByText(SHORT_REST)).toBeHidden();
  await dialog.getByRole("button", { name: "Publicar mesmo assim" }).click();
  await expect(page.getByText("Publicada", { exact: true })).toBeVisible();
  await expect(page.getByText(/^Publicada em .+ por Admin E2E\./)).toBeVisible();
  await expect(page.getByRole("button", { name: "Regerar funcionários" })).toBeHidden();
}
