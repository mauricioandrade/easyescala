import { existsSync } from "node:fs";
import { defineConfig, devices } from "@playwright/test";
import { PLATFORM_ADMIN_STATE } from "./support/env";

const ROOT_ENV_FILE = "../.env";
if (existsSync(ROOT_ENV_FILE)) process.loadEnvFile(ROOT_ENV_FILE);

export default defineConfig({
  testDir: "./tests",
  fullyParallel: true,
  forbidOnly: Boolean(process.env.CI),
  retries: process.env.CI ? 2 : 0,
  reporter: [["list"], ["html", { open: "never" }]],
  use: {
    baseURL: process.env.E2E_BASE_URL ?? "http://localhost:5173",
    locale: "pt-BR",
    timezoneId: "America/Sao_Paulo",
    trace: "on-first-retry",
  },
  projects: [
    { name: "setup", testMatch: /.*\.setup\.ts/, use: { trace: "off" } },
    {
      name: "chromium",
      use: { ...devices["Desktop Chrome"], storageState: PLATFORM_ADMIN_STATE },
      dependencies: ["setup"],
    },
  ],
});
