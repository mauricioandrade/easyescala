import { z } from "zod";

export const knownWarningSchema = z.object({
  employeeIds: z.array(z.string()).min(1, "Escolha pelo menos um funcionário."),
  reason: z.string().trim().min(10, "Escreva o motivo com pelo menos 10 letras.").max(500, "Use até 500 letras."),
});

export type KnownWarningValues = z.infer<typeof knownWarningSchema>;

export const KNOWN_WARNING_FIELDS = ["reason"] as const;
