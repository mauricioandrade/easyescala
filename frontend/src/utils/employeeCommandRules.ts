import { z } from "zod";

const departmentId = z.string().min(1, "Escolha o setor.");

export const transferSchema = z.object({
  departmentId,
  startDate: z.string().min(1, "Informe a data de início."),
});

export const dismissalSchema = z.object({
  dismissalDate: z.string().min(1, "Informe a data do desligamento."),
});

export const readmissionSchema = z.object({
  admissionDate: z.string().min(1, "Informe a data da nova admissão."),
  departmentId,
});

export type TransferValues = z.infer<typeof transferSchema>;
export type DismissalValues = z.infer<typeof dismissalSchema>;
export type ReadmissionValues = z.infer<typeof readmissionSchema>;
