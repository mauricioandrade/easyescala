import { z } from "zod";
import { CNPJ_FORMAT, normalizeCnpj } from "./formatCnpj";
import { emailSchema } from "./passwordRules";

const DEFAULT_TRIAL_DAYS = 30;

const required = (message: string) => z.string().trim().min(1, message);
const positiveNumber = z.number({ error: "Informe um número." })
  .int("Use um número inteiro.")
  .positive("Use um número maior que zero.");

export const companySchema = z.object({
  cnpj: z.string().refine((value) => CNPJ_FORMAT.test(normalizeCnpj(value)), "Informe um CNPJ com 14 caracteres."),
  legalName: required("Informe a razão social.").max(150, "Use até 150 caracteres."),
  tradeName: z.string().trim().max(150, "Use até 150 caracteres."),
  state: z.string().trim().regex(/^[A-Za-z]{2}$/, "Use a sigla do estado, como PE."),
  city: required("Informe o município.").max(120, "Use até 120 caracteres."),
  plan: required("Informe o plano.").max(50, "Use até 50 caracteres."),
  maxActiveEmployees: positiveNumber,
  trialDays: positiveNumber,
  admin: z.object({
    name: required("Informe o nome do admin.").max(150, "Use até 150 caracteres."),
    email: emailSchema,
  }),
});

export type CompanyValues = z.infer<typeof companySchema>;

export const COMPANY_DEFAULTS: CompanyValues = {
  cnpj: "",
  legalName: "",
  tradeName: "",
  state: "",
  city: "",
  plan: "",
  maxActiveEmployees: Number.NaN,
  trialDays: DEFAULT_TRIAL_DAYS,
  admin: { name: "", email: "" },
};

export const COMPANY_FIELDS = [
  "cnpj", "legalName", "tradeName", "state", "city", "plan", "maxActiveEmployees", "trialDays",
  "admin.name", "admin.email",
] as const;
