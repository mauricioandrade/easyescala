import { z } from "zod";

const NAME_MAX = 120;

const nameSchema = z.string().trim().min(1, "Informe o nome.").max(NAME_MAX, "Use até 120 caracteres.");

export const establishmentSchema = z.object({
  name: nameSchema,
  state: z.string().trim().regex(/^[A-Za-z]{2}$/, "Use a sigla do estado, como PE."),
  city: z.string().trim().min(1, "Informe o município.").max(NAME_MAX, "Use até 120 caracteres."),
});

export const departmentSchema = z.object({ name: nameSchema });

export type EstablishmentValues = z.infer<typeof establishmentSchema>;
export type DepartmentValues = z.infer<typeof departmentSchema>;

export const ESTABLISHMENT_FIELDS = ["name", "state", "city"] as const;
