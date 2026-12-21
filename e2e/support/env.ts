function required(name: string): string {
  const value = process.env[name];
  if (!value) throw new Error(`Set ${name} in the root .env file or in the environment to run the E2E tests.`);
  return value;
}

export const PLATFORM_ADMIN_STATE = ".auth/platform-admin.json";

export const MAILPIT_URL = process.env.E2E_MAILPIT_URL ?? "http://localhost:8025";

export function platformAdmin(): { email: string; password: string } {
  return {
    email: required("EASYESCALA_BOOTSTRAP_ADMIN_EMAIL"),
    password: required("EASYESCALA_BOOTSTRAP_ADMIN_PASSWORD"),
  };
}
