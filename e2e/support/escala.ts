import { expect, type Page } from "@playwright/test";
import { ESTABLISHMENT } from "./cadastros";

type ShiftData = { code: string; name: string; start: string; end: string; sundayStart?: string; slots: string };

const MORNING = "M · Manhã";
const AFTERNOON = "T · Tarde";
const OFF = "Folga";
const PATTERN = "Rodízio de 14 dias";
const FOURTEEN_DAYS = [MORNING, OFF, MORNING, MORNING, OFF, MORNING, MORNING,
  AFTERNOON, MORNING, AFTERNOON, OFF, AFTERNOON, OFF, AFTERNOON];

const SHIFTS: ShiftData[] = [
  { code: "M", name: "Manhã", start: "05:00", end: "13:00", sundayStart: "06:00", slots: "08:00, 09:00, 10:00" },
  { code: "T", name: "Tarde", start: "13:00", end: "21:00", slots: "14:00, 15:00, 16:00" },
];

export async function configureSchedule(page: Page, holiday: { date: string; name: string }): Promise<void> {
  await page.getByRole("link", { name: "Configurar escala" }).click();
  await startWeekOnSaturday(page);
  await page.getByRole("tab", { name: "Turnos" }).click();
  for (const shift of SHIFTS) await createShift(page, shift);
  await createPattern(page);
  await createHoliday(page, holiday);
}

async function startWeekOnSaturday(page: Page): Promise<void> {
  await page.getByRole("tab", { name: "Geral" }).click();
  await page.getByLabel("A semana da escala começa em").selectOption({ label: "Sábado" });
  const saved = page.waitForResponse((response) => response.request().method() === "PUT" && response.ok());
  await page.getByRole("button", { name: "Salvar" }).click();
  await saved;
}

async function createShift(page: Page, shift: ShiftData): Promise<void> {
  await page.getByRole("button", { name: "Novo turno" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByLabel("Código").fill(shift.code);
  await dialog.getByLabel("Nome", { exact: true }).fill(shift.name);
  await dialog.getByLabel("Início", { exact: true }).fill(shift.start);
  await dialog.getByLabel("Fim", { exact: true }).fill(shift.end);
  if (shift.sundayStart) {
    await dialog.getByLabel(/^Início em domingo/).fill(shift.sundayStart);
    await dialog.getByLabel(/^Fim em domingo/).fill(shift.end);
  }
  await dialog.getByLabel(/^Horários do café/).fill(shift.slots);
  await dialog.getByRole("button", { name: "Salvar" }).click();
  await expect(dialog).toBeHidden();
}

async function createPattern(page: Page): Promise<void> {
  await page.getByRole("tab", { name: "Padrões" }).click();
  await page.getByRole("button", { name: "Novo padrão" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByLabel("Nome", { exact: true }).fill(PATTERN);
  for (const [index, day] of FOURTEEN_DAYS.entries()) {
    await dialog.getByRole("button", { name: "Adicionar dia" }).click();
    await dialog.getByLabel(`Dia ${index + 1}`, { exact: true }).selectOption({ label: day });
  }
  await dialog.getByRole("button", { name: "Salvar" }).click();
  await expect(dialog).toBeHidden();
}

async function createHoliday(page: Page, holiday: { date: string; name: string }): Promise<void> {
  await page.getByRole("tab", { name: "Feriados" }).click();
  await page.getByLabel("Unidade").selectOption({ label: ESTABLISHMENT });
  await page.getByRole("button", { name: "Novo feriado" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByLabel("Data").fill(holiday.date);
  await dialog.getByLabel("Nome").fill(holiday.name);
  await dialog.getByRole("button", { name: "Salvar" }).click();
  await expect(dialog).toBeHidden();
}

export async function requireTwoPeoplePerShift(page: Page, department: string): Promise<void> {
  await page.getByRole("link", { name: "Configurar escala" }).click();
  await page.getByRole("tab", { name: "Cobertura" }).click();
  await page.getByLabel("Setor").selectOption({ label: `${ESTABLISHMENT} · ${department}` });
  for (const code of ["M", "T"]) {
    for (const day of ["dia útil", "sábado", "domingo", "feriado"]) {
      await page.getByLabel(`${code}, ${day}`).fill("2");
    }
  }
  await page.getByRole("button", { name: "Salvar" }).click();
  await expect(page.getByText("Cobertura mínima salva.")).toBeVisible();
}

export async function assignPattern(page: Page, assignment: { anchor: string; dayOff: number }): Promise<void> {
  await page.getByRole("button", { name: "Atribuir padrão" }).click();
  const dialog = page.getByRole("dialog");
  await dialog.getByLabel("Padrão").selectOption({ label: PATTERN });
  await dialog.getByLabel("Data do dia 1 do ciclo").fill(assignment.anchor);
  await dialog.getByLabel(new RegExp(`^Dia ${assignment.dayOff} \\(`)).selectOption({ label: OFF });
  await dialog.getByRole("button", { name: "Ver prévia" }).click();
  await expect(dialog.getByRole("list", { name: "Dias da prévia" }).getByRole("listitem")).toHaveCount(28);
  await dialog.getByRole("button", { name: "Atribuir", exact: true }).click();
  await expect(dialog).toBeHidden();
  await expect(page.getByText(`${PATTERN}, desde`)).toContainText("com 1 dia ajustado");
}

export async function openSchedule(page: Page, department: string, month: string): Promise<void> {
  await page.goto(`/escala?mes=${month}`);
  await page.getByLabel("Setor").selectOption({ label: `${ESTABLISHMENT} · ${department}` });
}
